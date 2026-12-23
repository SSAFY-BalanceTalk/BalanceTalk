package com.ssafy.domain.topic;

import com.ssafy.global.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.game.timer.enabled=false", "spring.datasource.url=jdbc:h2:mem:suggestion;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
        "spring.datasource.password=", "spring.security.oauth2.client.registration.google.client-id=test",
        "spring.security.oauth2.client.registration.google.client-secret=test",
        "jwt.secret=topic-suggestion-integration-test-only-123", "app.frontend-url=http://localhost:5173",
        "spring.ai.openai.base-url=http://localhost:9999", "spring.ai.openai.api-key=test",
        "spring.ai.openai.chat.model=test", "app.upload-dir=target/test-uploads"
})
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TopicSuggestionTest {
    private static final long USER = 1;
    private static final long ADMIN = 2;
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1, 2, 3, 4};
    private static final Path UPLOADS = Path.of("target/test-uploads");

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @Autowired JwtTokenProvider tokens;

    @BeforeAll
    void schema() {
        db.execute("""
                CREATE TABLE users(id BIGINT PRIMARY KEY, nickname VARCHAR(12));
                CREATE TABLE categories(id BIGINT PRIMARY KEY, name VARCHAR(20), display_order INT, created_at TIMESTAMP);
                CREATE TABLE topics(id BIGINT AUTO_INCREMENT PRIMARY KEY, category_id BIGINT, question VARCHAR(100),
                    assumptions VARCHAR(500), side_a_label VARCHAR(50), side_b_label VARCHAR(50),
                    side_a_image_url VARCHAR(255), side_b_image_url VARCHAR(255), status VARCHAR(20) DEFAULT 'ACTIVE',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
                CREATE TABLE topic_suggestions(id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT, category_id BIGINT,
                    question VARCHAR(100), assumptions VARCHAR(500), side_a_label VARCHAR(50), side_b_label VARCHAR(50),
                    side_a_image_url VARCHAR(255), side_b_image_url VARCHAR(255), status VARCHAR(20),
                    reject_reason VARCHAR(200), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, reviewed_at TIMESTAMP);
                CREATE TABLE rooms(id BIGINT PRIMARY KEY, selected_topic_id BIGINT);
                INSERT INTO users VALUES (1, '제안자'), (2, '관리자');
                INSERT INTO categories VALUES (5, '음식', 1, CURRENT_TIMESTAMP), (6, '일상', 2, CURRENT_TIMESTAMP);
                """);
    }

    @BeforeEach
    void clear() throws IOException {
        db.execute("DELETE FROM topics; DELETE FROM topic_suggestions; DELETE FROM rooms;");
        for (Path file : storedFiles()) {
            Files.delete(file);
        }
    }

    @Test
    void 관리자_API는_관리자만_부를_수_있다() throws Exception {
        create(USER, form("/api/admin/topics", "부먹 찍먹")).andExpect(status().isForbidden());
        mvc.perform(form("/api/admin/topics", "부먹 찍먹")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/topic-suggestions").header("Authorization", bearer(USER)))
                .andExpect(status().isForbidden());
        reject(USER, 1, "사유").andExpect(status().isForbidden());
        assertEquals(0, count("topics"));

        long topicId = addTopic();
        create(USER, update(topicId, "바꾼 질문")).andExpect(status().isForbidden());
        delete(USER, topicId).andExpect(status().isForbidden());
        assertEquals("원래 질문", db.queryForObject("SELECT question FROM topics WHERE status = 'ACTIVE'", String.class));
    }

    @Test
    void 관리자가_추가한_주제는_바로_목록에_나오고_이미지를_볼_수_있다() throws Exception {
        create(ADMIN, form("/api/admin/topics", "  부먹 찍먹  ").file(image("sideAImage", PNG)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.question").value("부먹 찍먹"))
                .andExpect(jsonPath("$.sideBImageUrl").isEmpty());

        mvc.perform(get("/api/categories/5/topics").header("Authorization", bearer(USER)))
                .andExpect(jsonPath("$.length()").value(1));
        String path = db.queryForObject("SELECT side_a_image_url FROM topics", String.class);
        mvc.perform(get("/api/images" + path)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG)).andExpect(content().bytes(PNG));
        // 처음부터 있던 카드 이미지는 jar 안에서 읽는다.
        mvc.perform(get("/api/images/cards/love-1-a.webp")).andExpect(status().isOk());
        mvc.perform(get("/api/images/topics/none.png")).andExpect(status().isNotFound());
    }

    @Test
    void 제안은_승인해야_주제가_되고_두_번_승인할_수_없다() throws Exception {
        long id = suggest(PNG);
        assertEquals(0, count("topics"));
        mvc.perform(get("/api/admin/topic-suggestions").header("Authorization", bearer(ADMIN)))
                .andExpect(jsonPath("$[0].nickname").value("제안자"));

        // 관리자가 문구를 고치고 B 이미지는 뺀다.
        create(ADMIN, form("/api/admin/topic-suggestions/" + id + "/approve", "고친 질문"), "removeSideBImage")
                .andExpect(status().isOk());
        create(ADMIN, form("/api/admin/topic-suggestions/" + id + "/approve", "고친 질문"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("SUGGESTION_ALREADY_REVIEWED"));

        assertEquals(1, count("topics"));
        var topic = db.queryForMap("SELECT * FROM topics");
        assertEquals("고친 질문", topic.get("question"));
        assertNull(topic.get("side_b_image_url"));
        assertEquals(1, storedFiles().length);
        mvc.perform(get("/api/topic-suggestions/me").header("Authorization", bearer(USER)))
                .andExpect(jsonPath("$[0].status").value("APPROVED"));
    }

    @Test
    void 거절하면_사유가_남고_이미지는_지워진다() throws Exception {
        long id = suggest(PNG);
        reject(ADMIN, id, " ").andExpect(status().isBadRequest());
        reject(ADMIN, id, "비슷한 주제가 있어요").andExpect(status().isNoContent());

        assertEquals(0, count("topics"));
        assertEquals(0, storedFiles().length);
        mvc.perform(get("/api/topic-suggestions/me").header("Authorization", bearer(USER)))
                .andExpect(jsonPath("$[0].rejectReason").value("비슷한 주제가 있어요"));
        mvc.perform(get("/api/topic-suggestions/me").header("Authorization", bearer(ADMIN)))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void 이미지가_아닌_파일이면_아무것도_저장하지_않는다() throws Exception {
        create(USER, form("/api/topic-suggestions", "질문")
                .file(image("sideAImage", PNG)).file(image("sideBImage", "<script>".getBytes())))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_IMAGE"));
        create(USER, form("/api/topic-suggestions", "가".repeat(101))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("질문은 100자까지 입력할 수 있습니다."));

        assertEquals(0, count("topic_suggestions"));
        assertEquals(0, storedFiles().length);
    }

    @Test
    void 검토를_기다리는_제안은_5개까지다() throws Exception {
        for (int i = 0; i < 5; i++) {
            suggest(null);
        }
        create(USER, form("/api/topic-suggestions", "여섯 번째")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TOO_MANY_SUGGESTIONS"));
    }

    @Test
    void 주제를_바꾸면_고르지_않은_이미지는_그대로다() throws Exception {
        long id = addTopic();
        db.update("INSERT INTO rooms VALUES (1, ?)", id);
        String before = db.queryForObject("SELECT side_a_image_url FROM topics", String.class);

        create(ADMIN, update(id, "바꾼 질문"), "removeSideBImage").andExpect(status().isNoContent());
        var topic = db.queryForMap("SELECT * FROM topics");
        assertEquals("바꾼 질문", topic.get("question"));
        assertEquals(before, topic.get("side_a_image_url"));
        assertNull(topic.get("side_b_image_url"));
        assertEquals(id, db.queryForObject("SELECT selected_topic_id FROM rooms", Long.class));

        // 다른 카테고리로 옮기면 이 주제를 골라 둔 방은 랜덤으로 돌아간다. 카드가 쓸 수 있는 예전 파일은 남긴다.
        var moved = update(id, "바꾼 질문", 6).file(image("sideAImage", PNG));
        create(ADMIN, moved).andExpect(status().isNoContent());
        assertEquals(6L, db.queryForObject("SELECT category_id FROM topics", Long.class));
        assertNotEquals(before, db.queryForObject("SELECT side_a_image_url FROM topics", String.class));
        assertNull(db.queryForObject("SELECT selected_topic_id FROM rooms", Long.class));
        mvc.perform(get("/api/images" + before)).andExpect(status().isOk());
    }

    @Test
    void 삭제한_주제는_목록에서_빠지고_다시_바꿀_수_없다() throws Exception {
        long id = addTopic();
        db.update("INSERT INTO rooms VALUES (1, ?)", id);

        delete(ADMIN, id).andExpect(status().isNoContent());
        mvc.perform(get("/api/categories/5/topics").header("Authorization", bearer(USER)))
                .andExpect(jsonPath("$.length()").value(0));
        assertEquals("DELETED", db.queryForObject("SELECT status FROM topics", String.class));
        assertNull(db.queryForObject("SELECT selected_topic_id FROM rooms", Long.class));

        delete(ADMIN, id).andExpect(status().isNotFound());
        create(ADMIN, update(id, "바꾼 질문")).andExpect(status().isNotFound());
    }

    private long addTopic() throws Exception {
        create(ADMIN, form("/api/admin/topics", "원래 질문")
                .file(image("sideAImage", PNG)).file(image("sideBImage", PNG))).andExpect(status().isCreated());
        return db.queryForObject("SELECT MAX(id) FROM topics", Long.class);
    }

    private MockMultipartHttpServletRequestBuilder update(long id, String question) {
        return update(id, question, 5);
    }

    private MockMultipartHttpServletRequestBuilder update(long id, String question, long categoryId) {
        var request = form("/api/admin/topics/" + id, question, categoryId);
        request.with(r -> {
            r.setMethod("PUT");
            return r;
        });
        return request;
    }

    private ResultActions delete(long userId, long id) throws Exception {
        return mvc.perform(MockMvcRequestBuilders.delete("/api/admin/topics/" + id)
                .header("Authorization", bearer(userId)));
    }

    private long suggest(byte[] images) throws Exception {
        var request = form("/api/topic-suggestions", "제안 질문");
        if (images != null) {
            request.file(image("sideAImage", images)).file(image("sideBImage", images));
        }
        create(USER, request).andExpect(status().isCreated());
        return db.queryForObject("SELECT MAX(id) FROM topic_suggestions", Long.class);
    }

    private MockMultipartHttpServletRequestBuilder form(String url, String question) {
        return form(url, question, 5);
    }

    private MockMultipartHttpServletRequestBuilder form(String url, String question, long categoryId) {
        var request = multipart(url);
        request.param("categoryId", String.valueOf(categoryId)).param("question", question)
                .param("sideALabel", "부먹").param("sideBLabel", "찍먹");
        return request;
    }

    private ResultActions create(long userId, MockMultipartHttpServletRequestBuilder request, String... flags)
            throws Exception {
        for (String flag : flags) {
            request.param(flag, "true");
        }
        return mvc.perform(request.header("Authorization", bearer(userId)));
    }

    private ResultActions reject(long userId, long id, String reason) throws Exception {
        return mvc.perform(post("/api/admin/topic-suggestions/" + id + "/reject")
                .header("Authorization", bearer(userId))
                .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"" + reason + "\"}"));
    }

    private static MockMultipartFile image(String name, byte[] content) {
        return new MockMultipartFile(name, "a.png", "image/png", content);
    }

    private String bearer(long userId) {
        return "Bearer " + tokens.createAccessToken(userId, userId == ADMIN ? "ADMIN" : "USER");
    }

    private int count(String table) {
        return db.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    private static Path[] storedFiles() throws IOException {
        try (var files = Files.list(UPLOADS.resolve("topics"))) {
            return files.toArray(Path[]::new);
        }
    }
}
