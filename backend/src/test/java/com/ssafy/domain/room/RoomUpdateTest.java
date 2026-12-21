package com.ssafy.domain.room;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RoomUpdateTest extends RoomApiTestSupport {
    private static final String SETTINGS = """
            {"title":"  새 제목  ","categoryId":8,"selectedTopicId":81,
             "openingSeconds":30,"debateSeconds":120,"closingSeconds":90}
            """;

    @BeforeEach
    void prepareSettings() {
        db.execute("CREATE TABLE topics(id BIGINT, category_id BIGINT, status VARCHAR(20))");
        db.execute("INSERT INTO topics VALUES (71,7,'ACTIVE'),(81,8,'ACTIVE'),(82,8,'ACTIVE'),(91,9,'INACTIVE')");
        db.execute("ALTER TABLE rooms ADD selected_topic_id BIGINT DEFAULT 71");
        db.execute("UPDATE rooms SET status = 'WAITING' WHERE id = 2");
        db.execute("UPDATE room_members SET is_ready = TRUE WHERE room_id = 2");
    }

    private MockHttpServletRequestBuilder update(int id, String body) {
        return put("/api/rooms/{id}/settings", id).contentType("application/json").content(body);
    }

    @Test
    void switchingBetweenRandomAndPickedResetsReadiness() throws Exception {
        String random = SETTINGS.replace("81", "null");
        mvc.perform(update(2, random).with(asUser(2))).andExpect(status().isNoContent());
        assertReadyCount(0);
        assertEquals(1, db.queryForObject(
                "SELECT COUNT(*) FROM rooms WHERE id = 2 AND selected_topic_id IS NULL", Integer.class));
        db.execute("UPDATE room_members SET is_ready = TRUE WHERE room_id = 2");
        mvc.perform(update(2, random).with(asUser(2))).andExpect(status().isNoContent());
        assertReadyCount(2);
        mvc.perform(update(2, SETTINGS).with(asUser(2))).andExpect(status().isNoContent());
        assertReadyCount(0);
        assertEquals(81L, db.queryForObject("SELECT selected_topic_id FROM rooms WHERE id = 2", Long.class));
    }

    @Test
    void createRandomRoomOnlyWhenActiveCandidatesExist() throws Exception {
        db.execute("ALTER TABLE rooms ALTER COLUMN id BIGINT AUTO_INCREMENT");
        db.execute("ALTER TABLE rooms ALTER COLUMN id RESTART WITH 10");
        db.execute("INSERT INTO users VALUES (6,'six')");
        for (int category : new int[]{9, 8}) {
            mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/rooms")
                    .with(asUser(6)).contentType("application/json")
                    .content("""
                            {"title":"랜덤 방","categoryId":%d}
                            """.formatted(category)))
                    .andExpect(status().is(category == 9 ? 400 : 201));
        }
        assertEquals(1, db.queryForObject(
                "SELECT COUNT(*) FROM rooms WHERE category_id = 8 AND selected_topic_id IS NULL", Integer.class));
    }

    private void assertReadyCount(int expected) {
        assertEquals(expected, db.queryForObject(
                "SELECT COUNT(*) FROM room_members WHERE room_id = 2 AND is_ready = TRUE", Integer.class));
    }

    @Test
    void hostUpdatesSettingsAndOnlyActualChangesResetBothPlayers() throws Exception {
        mvc.perform(update(2, SETTINGS).with(asUser(2))).andExpect(status().isNoContent());
        assertEquals(1, db.queryForObject("""
                SELECT COUNT(*) FROM rooms WHERE id = 2 AND title = '새 제목'
                AND category_id = 8 AND selected_topic_id = 81 AND opening_seconds = 30
                AND debate_seconds = 120 AND closing_seconds = 90 AND status = 'WAITING'
                """, Integer.class));
        assertReadyCount(0);
        db.execute("UPDATE room_members SET is_ready = TRUE WHERE room_id = 2");
        mvc.perform(update(2, SETTINGS).with(asUser(2))).andExpect(status().isNoContent());
        assertReadyCount(2);
        mvc.perform(update(2, SETTINGS.replace("81", "82")).with(asUser(2))).andExpect(status().isNoContent());
        assertReadyCount(0);
    }

    @Test
    void rejectsUnauthorizedOrUnavailableRoom() throws Exception {
        mvc.perform(update(2, SETTINGS)).andExpect(status().isUnauthorized());
        mvc.perform(update(2, SETTINGS).with(asUser(3))).andExpect(status().isForbidden());
        mvc.perform(update(2, SETTINGS).with(asUser(1))).andExpect(status().isNotFound());
        mvc.perform(update(4, SETTINGS).with(asUser(5))).andExpect(status().isNotFound());
        db.execute("UPDATE rooms SET status = 'PLAYING' WHERE id = 2");
        mvc.perform(update(2, SETTINGS).with(asUser(2))).andExpect(status().isConflict());
        assertReadyCount(2);
    }

    @Test
    void invalidSettingsPreserveRoomAndReadiness() throws Exception {
        for (String body : new String[]{"{}", SETTINGS.replace("새 제목", "A"),
                SETTINGS.replace("120", "0"), SETTINGS.replace("81", "71")}) {
            mvc.perform(update(2, body).with(asUser(2))).andExpect(status().isBadRequest());
        }
        assertEquals("second", db.queryForObject("SELECT title FROM rooms WHERE id = 2", String.class));
        assertReadyCount(2);
    }
}
