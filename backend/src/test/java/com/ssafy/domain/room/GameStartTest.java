package com.ssafy.domain.room;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GameStartTest extends RoomApiTestSupport {
    private static final String URL = "/api/rooms/1/games";

    @BeforeEach
    void prepareGame() throws Exception {
        db.execute("ALTER TABLE rooms ADD PRIMARY KEY(id)");
        db.execute("ALTER TABLE users ADD PRIMARY KEY(id)");
        db.execute("ALTER TABLE rooms ADD selected_topic_id BIGINT");
        db.execute("""
                CREATE TABLE topics(id BIGINT PRIMARY KEY, category_id BIGINT, status VARCHAR(20),
                question VARCHAR(100), assumptions VARCHAR(500), side_a_label VARCHAR(50), side_b_label VARCHAR(50))
                """);
        db.execute(Files.readString(Path.of("db/game-schema.sql")));
        db.execute("""
                INSERT INTO topics VALUES (10,7,'ACTIVE','Q',NULL,'A','B'),
                (11,8,'ACTIVE','Other',NULL,'X','Y'),(12,7,'DELETED','Old',NULL,'X','Y')
                """);
        db.execute("INSERT INTO users VALUES (6,'six')");
        db.execute("INSERT INTO room_members VALUES (1,6,2,false,true)");
        db.execute("UPDATE room_members SET is_ready=true WHERE room_id=1");
    }

    @Test
    void onlyReadyPairAndHostCanStart() throws Exception {
        mvc.perform(post(URL).with(asUser(6))).andExpect(status().isForbidden());
        db.execute("UPDATE room_members SET is_ready=false WHERE user_id=6");
        mvc.perform(post(URL).with(asUser(1))).andExpect(status().isConflict());
        db.execute("DELETE FROM room_members WHERE user_id=6");
        mvc.perform(post(URL).with(asUser(1))).andExpect(status().isConflict());
        assertEquals(0, db.queryForObject("SELECT COUNT(*) FROM games", Integer.class));
    }

    @Test
    void mutualSkipRequiresFreshConsentForEveryStage() throws Exception {
        mvc.perform(post(URL).with(asUser(1))).andExpect(status().isOk());
        String path = URL + "/1/stages/{stage}/skip?agreed=true";
        mvc.perform(put(path, "OPENING").with(asUser(3))).andExpect(status().isNotFound());
        mvc.perform(put(path, "OPENING").with(asUser(1))).andExpect(jsonPath("$.mySkip").value(true));
        mvc.perform(put(path, "OPENING").with(asUser(1))).andExpect(jsonPath("$.stage").value("OPENING"));
        mvc.perform(put(URL + "/1/stages/OPENING/skip?agreed=false").with(asUser(1)))
                .andExpect(jsonPath("$.mySkip").value(false));
        mvc.perform(put(path, "OPENING").with(asUser(6))).andExpect(jsonPath("$.stage").value("OPENING"));
        mvc.perform(put(path, "OPENING").with(asUser(1))).andExpect(jsonPath("$.stage").value("FREE_DEBATE"))
                .andExpect(jsonPath("$.mySkip").value(false)).andExpect(jsonPath("$.opponentSkip").value(false));
        mvc.perform(put(path, "OPENING").with(asUser(6))).andExpect(status().isConflict());
        mvc.perform(put(path, "FREE_DEBATE").with(asUser(6))).andExpect(status().isOk());
        mvc.perform(put(path, "FREE_DEBATE").with(asUser(1))).andExpect(jsonPath("$.stage").value("CLOSING"));
        mvc.perform(put(path, "CLOSING").with(asUser(1))).andExpect(status().isOk());
        mvc.perform(put(path, "CLOSING").with(asUser(6))).andExpect(jsonPath("$.status").value("JUDGING"));
        mvc.perform(put(path, "CLOSING").with(asUser(6))).andExpect(status().isConflict());
    }

    @Test
    void randomStartAndLeave() throws Exception {
        mvc.perform(post(URL).with(asUser(1))).andExpect(status().isOk())
                .andExpect(jsonPath("$.topicId").value(10)).andExpect(jsonPath("$.stage").value("OPENING"));
        mvc.perform(post(URL).with(asUser(1))).andExpect(status().isConflict());
        mvc.perform(get(URL+"/current").with(asUser(6))).andExpect(jsonPath("$.gameId").value(1));
        mvc.perform(get(URL+"/current").with(asUser(3))).andExpect(status().isNotFound());
        assertEquals(2, db.queryForObject("SELECT COUNT(DISTINCT side) FROM game_players", Integer.class));
        mvc.perform(delete(URL+"/1/players/me").with(asUser(1))).andExpect(status().isOk());
        assertEquals("CANCELLED", db.queryForObject("SELECT status FROM games", String.class));
        assertEquals("WAITING", db.queryForObject("SELECT status FROM rooms WHERE id=1", String.class));
        assertTrue(db.queryForObject("SELECT is_host AND NOT is_ready FROM room_members WHERE user_id=6", Boolean.class));
    }

    @Test
    void selectedTopicMustBeActiveAndMatchCategory() throws Exception {
        db.execute("UPDATE rooms SET selected_topic_id=11 WHERE id=1");
        mvc.perform(post(URL).with(asUser(1))).andExpect(status().isConflict());
        db.execute("UPDATE topics SET category_id=7 WHERE id=11");
        mvc.perform(post(URL).with(asUser(1))).andExpect(jsonPath("$.topicId").value(11));
    }
}
