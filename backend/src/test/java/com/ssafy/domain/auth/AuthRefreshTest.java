package com.ssafy.domain.auth;

import com.ssafy.domain.auth.service.AuthService;
import com.ssafy.global.security.jwt.JwtTokenProvider;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.game.timer.enabled=false", "spring.datasource.url=jdbc:h2:mem:auth;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
        "spring.datasource.password=", "spring.security.oauth2.client.registration.google.client-id=test",
        "spring.security.oauth2.client.registration.google.client-secret=test",
        "jwt.secret=auth-refresh-integration-test-only-123456789", "app.frontend-url=http://localhost:5173",
        "spring.ai.openai.base-url=http://localhost:9999", "spring.ai.openai.api-key=test",
        "spring.ai.openai.chat.model=test"
})
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AuthRefreshTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @Autowired AuthService auth;
    @Autowired JwtTokenProvider tokens;

    @BeforeAll
    void schema() {
        db.execute("""
                CREATE TABLE users(id BIGINT PRIMARY KEY, provider VARCHAR(20), provider_id VARCHAR(255), email VARCHAR(255),
                    nickname VARCHAR(12), profile_image_url VARCHAR(512), role VARCHAR(20), status VARCHAR(20),
                    created_at TIMESTAMP, updated_at TIMESTAMP, deleted_at TIMESTAMP);
                CREATE TABLE refresh_tokens(id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT, token_hash CHAR(64) UNIQUE,
                    expires_at TIMESTAMP, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
                """);
    }

    @BeforeEach
    void setup() {
        db.execute("""
                DELETE FROM refresh_tokens;
                DELETE FROM users;
                INSERT INTO users(id, email, role, status) VALUES (1, 'a@b.c', 'USER', 'ACTIVE');
                """);
    }

    private ResultActions refresh(String token) throws Exception {
        return mvc.perform(post("/api/auth/refresh").cookie(new Cookie("refreshToken", token)));
    }

    @Test
    void 쿠키로_새_AccessToken을_받아_API를_부른다() throws Exception {
        String raw = auth.issueRefreshToken(1);
        assertNotEquals(raw, db.queryForObject("SELECT token_hash FROM refresh_tokens", String.class));

        String body = refresh(raw).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String access = body.substring(body.indexOf(":\"") + 2, body.lastIndexOf('"'));
        assertEquals(1L, tokens.getUserId(access));
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk()).andExpect(jsonPath("$.userId").value(1));
        // 여러 탭이 동시에 재발급해도 서로 로그아웃되지 않도록 같은 토큰을 다시 쓸 수 있다.
        refresh(raw).andExpect(status().isOk());
    }

    @Test
    void 없거나_만료됐거나_탈퇴한_회원의_토큰은_401이다() throws Exception {
        mvc.perform(post("/api/auth/refresh")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"));
        refresh("forged").andExpect(status().isUnauthorized());

        String raw = auth.issueRefreshToken(1);
        db.update("UPDATE users SET status = 'DELETED'");
        refresh(raw).andExpect(status().isUnauthorized());
        db.update("UPDATE users SET status = 'ACTIVE'");
        db.update("UPDATE refresh_tokens SET expires_at = '2020-01-01'");
        refresh(raw).andExpect(status().isUnauthorized());

        auth.issueRefreshToken(1); // 다시 로그인하면 만료된 토큰을 정리한다
        assertEquals(1, db.queryForObject("SELECT COUNT(*) FROM refresh_tokens", Integer.class));
    }

    @Test
    void 로그아웃하면_이_브라우저의_토큰만_폐기한다() throws Exception {
        String mine = auth.issueRefreshToken(1);
        String other = auth.issueRefreshToken(1);

        mvc.perform(post("/api/auth/logout").cookie(new Cookie("refreshToken", mine)))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("refreshToken", 0))
                .andExpect(cookie().httpOnly("refreshToken", true))
                .andExpect(cookie().path("refreshToken", "/api/auth"));
        refresh(mine).andExpect(status().isUnauthorized());
        refresh(other).andExpect(status().isOk());
        mvc.perform(post("/api/auth/logout")).andExpect(status().isNoContent());
    }
}
