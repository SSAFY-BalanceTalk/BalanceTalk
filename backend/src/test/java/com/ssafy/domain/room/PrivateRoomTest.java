package com.ssafy.domain.room;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PrivateRoomTest extends RoomApiTestSupport {
    private static final String ACCESS = "/api/rooms/{id}/access";
    private static final String PRIVATE = """
            {"visibility":"PRIVATE","password":"secret"}
            """;

    @BeforeEach
    void setupRooms() {
        db.execute("INSERT INTO users VALUES (6,'six'),(7,'seven')");
        db.execute("CREATE TABLE topics(id BIGINT, category_id BIGINT, status VARCHAR(20))");
        db.execute("INSERT INTO topics VALUES (71,7,'ACTIVE')");
        db.execute("ALTER TABLE rooms ADD selected_topic_id BIGINT");
        db.execute("ALTER TABLE rooms ALTER COLUMN id BIGINT AUTO_INCREMENT");
        db.execute("ALTER TABLE rooms ALTER COLUMN id RESTART WITH 10");
    }

    private MockHttpServletRequestBuilder create(String password) {
        return post("/api/rooms").with(asUser(6)).contentType("application/json").content("""
                {"title":"locked","categoryId":7,"visibility":"PRIVATE","password":"%s"}
                """.formatted(password));
    }

    @Test
    void onlyHostReceivesInviteAndTopicWhenRestoringMembership() throws Exception {
        db.execute("UPDATE rooms SET status='WAITING', invite_code='ABC123', selected_topic_id=71 WHERE id=2");
        mvc.perform(get("/api/rooms/me").with(asUser(2)))
                .andExpect(jsonPath("$.inviteCode").value("ABC123"))
                .andExpect(jsonPath("$.selectedTopicId").value(71));
        mvc.perform(get("/api/rooms/me").with(asUser(3)))
                .andExpect(jsonPath("$.room.roomId").value(2))
                .andExpect(jsonPath("$.inviteCode").doesNotExist())
                .andExpect(jsonPath("$.selectedTopicId").doesNotExist());
        mvc.perform(get("/api/rooms/me").with(asUser(6))).andExpect(content().string(""));
    }

    @Test
    void codeLocatesRoomButCannotReplacePassword() throws Exception {
        mvc.perform(create("abc")).andExpect(status().isBadRequest());
        mvc.perform(create("secret")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.inviteCode").isString()).andExpect(jsonPath("$.passwordHash").doesNotExist());
        String code = db.queryForObject("SELECT invite_code FROM rooms WHERE id=10", String.class);
        assertTrue(code.matches("[A-Z0-9]{6}"));
        assertNotEquals("secret", db.queryForObject("SELECT password_hash FROM rooms WHERE id=10", String.class));
        mvc.perform(get("/api/rooms/invites/" + code.toLowerCase(java.util.Locale.ROOT)))
                .andExpect(jsonPath("$.roomId").value(10)).andExpect(jsonPath("$.visibility").value("PRIVATE"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist()).andExpect(jsonPath("$.inviteCode").doesNotExist());
        String join = "/api/rooms/10/join";
        mvc.perform(post(join).with(asUser(7))).andExpect(status().isForbidden());
        mvc.perform(post(join).with(asUser(7)).contentType("application/json")
                .content("{\"password\":\"wrong\"}")).andExpect(status().isForbidden());
        mvc.perform(get("/api/rooms/10").with(asUser(7))).andExpect(status().isNotFound());
        mvc.perform(post(join).with(asUser(7)).contentType("application/json")
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.members.length()").value(2));
        mvc.perform(get("/api/rooms/10").with(asUser(7))).andExpect(status().isOk());
    }

    @Test
    void onlyHostCanRotateCodeAndChangeAccess() throws Exception {
        db.execute("UPDATE rooms SET status='WAITING', invite_code='ABC123' WHERE id=2");
        String issue = "/api/rooms/2/invite-code";
        mvc.perform(post(issue).with(asUser(3))).andExpect(status().isForbidden());
        mvc.perform(post(issue).with(asUser(2))).andExpect(status().isOk());
        mvc.perform(get("/api/rooms/invites/ABC123")).andExpect(status().isNotFound());
        mvc.perform(put(ACCESS, 2).with(asUser(3)).contentType("application/json").content(PRIVATE))
                .andExpect(status().isForbidden());
        mvc.perform(put(ACCESS, 2).with(asUser(2)).contentType("application/json").content(PRIVATE))
                .andExpect(status().isNoContent());
        assertEquals(0, db.queryForObject("SELECT COUNT(*) FROM room_members WHERE room_id=2 AND is_ready", Integer.class));
        mvc.perform(put(ACCESS, 2).with(asUser(2)).contentType("application/json")
                .content(PRIVATE.replace("secret", "changed"))).andExpect(status().isNoContent());
        mvc.perform(delete("/api/rooms/2/members/me").with(asUser(3))).andExpect(status().isNoContent());
        mvc.perform(post("/api/rooms/2/join").with(asUser(3)).contentType("application/json")
                .content("{\"password\":\"secret\"}")).andExpect(status().isForbidden());
        mvc.perform(put(ACCESS, 2).with(asUser(2)).contentType("application/json")
                .content("{\"visibility\":\"PUBLIC\"}")).andExpect(status().isNoContent());
        assertNull(db.queryForObject("SELECT password_hash FROM rooms WHERE id=2", String.class));
        mvc.perform(post("/api/rooms/2/join").with(asUser(3))).andExpect(status().isOk());
    }
}
