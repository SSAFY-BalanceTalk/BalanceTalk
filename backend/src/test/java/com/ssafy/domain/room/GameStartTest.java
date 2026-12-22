package com.ssafy.domain.room;

import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.game.service.GameStageScheduler;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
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
        db.execute(Files.readString(Path.of("db/argument-schema.sql")));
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
    void topicRevealDoesNotShortenOpeningTime() {
        var before = java.time.Instant.now();
        var game = gameService.start(1, 1);
        var after = java.time.Instant.now();
        // 1단계 60초 + 주제 공개 연출 4초
        assertFalse(game.endsAt().isBefore(before.plusSeconds(64).minusMillis(5)));
        assertFalse(game.endsAt().isAfter(after.plusSeconds(64).plusMillis(5)));
        // 연출이 끝나기 전에 건너뛰어도 2단계 시간은 그대로다.
        gameService.vote(1, 1, 1, GameStage.OPENING, true);
        var debate = gameService.vote(1, 1, 6, GameStage.OPENING, true);
        assertEquals(GameStage.FREE_DEBATE, debate.stage());
        assertFalse(debate.endsAt().isAfter(java.time.Instant.now().plusSeconds(180).plusMillis(5)));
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
    void scheduledTaskRunsWithoutClientRequest() throws Exception {
        gameService.start(1, 1);
        db.execute("UPDATE games SET stage_ends_at = CURRENT_TIMESTAMP");
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean(GameStageScheduler.class, () -> scheduler);
            context.refresh();
            long deadline = System.nanoTime() + 5_000_000_000L;
            while (gameService.current(1, 1).stage() == GameStage.OPENING && System.nanoTime() < deadline) {
                Thread.sleep(50);
            }
            assertEquals(GameStage.FREE_DEBATE, gameService.current(1, 1).stage());
        }
    }

    @Test
    void concurrentSecondVoteAndTimeoutAdvanceOnlyOnce() throws Exception {
        gameService.start(1, 1);
        gameService.vote(1, 1, 1, GameStage.OPENING, true);
        db.execute("UPDATE games SET stage_ends_at = CURRENT_TIMESTAMP");
        var barrier = new CyclicBarrier(2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var expiration = executor.submit(() -> {
                barrier.await();
                gameService.expire(1);
                return null;
            });
            var vote = executor.submit(() -> {
                barrier.await();
                return mvc.perform(put(URL + "/1/stages/OPENING/skip?agreed=true").with(asUser(6)))
                        .andReturn().getResponse().getStatus();
            });
            expiration.get();
            int status = vote.get();
            assertTrue(status == 200 || status == 409);
        }
        var state = gameService.current(1, 6);
        assertEquals(GameStage.FREE_DEBATE, state.stage());
        assertFalse(state.mySkip() || state.opponentSkip());
    }

    private org.springframework.test.web.servlet.ResultActions submit(long user, String stage, String text)
            throws Exception {
        return mvc.perform(post(URL + "/1/stages/{stage}/arguments", stage).with(asUser(user))
                .contentType("application/json").content("""
                        {"content":"%s"}
                        """.formatted(text)));
    }

    @Test
    void argumentsStayPrivateUntilBothSubmit() throws Exception {
        var host = gameService.start(1, 1);
        submit(1, "OPENING", "first secret").andExpect(status().isOk())
                .andExpect(jsonPath("$.myArgument").value("first secret"));
        mvc.perform(get(URL + "/current").with(asUser(6)))
                .andExpect(jsonPath("$.opponentSubmitted").value(true))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("first secret"))));
        submit(1, "OPENING", "edit").andExpect(status().isConflict());
        submit(6, "OPENING", "reply").andExpect(jsonPath("$.stage").value("FREE_DEBATE"));
        var open = gameService.current(1, 6);
        assertEquals("first secret", host.mySide().equals("A") ? open.openingA() : open.openingB());
        assertEquals("reply", host.mySide().equals("A") ? open.openingB() : open.openingA());
        expireStage();
        submit(6, "CLOSING", "last secret").andExpect(status().isOk());
        mvc.perform(get(URL + "/current").with(asUser(1)))
                .andExpect(jsonPath("$.opponentSubmitted").value(true))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("last secret"))));
        submit(1, "CLOSING", "done").andExpect(jsonPath("$.status").value("JUDGING"));
        var end = gameService.current(1, 1);
        assertEquals("last secret", host.mySide().equals("A") ? end.closingB() : end.closingA());
        submit(6, "CLOSING", "edit").andExpect(status().isConflict());
    }

    @Test
    void invalidArgumentsAreRejectedAndTimeoutRevealsOnlySubmittedText() throws Exception {
        gameService.start(1, 1);
        submit(3, "OPENING", "other").andExpect(status().isNotFound());
        submit(1, "FREE_DEBATE", "chat").andExpect(status().isBadRequest());
        submit(1, "CLOSING", "early").andExpect(status().isConflict());
        submit(1, "OPENING", "   ").andExpect(status().isBadRequest());
        submit(1, "OPENING", "가".repeat(501)).andExpect(status().isBadRequest());
        submit(1, "OPENING", "가".repeat(500)).andExpect(status().isOk());
        db.execute("UPDATE games SET stage_ends_at = CURRENT_TIMESTAMP");
        submit(6, "OPENING", "late").andExpect(status().isConflict());
        scheduler.tick();
        var state = gameService.current(1, 6);
        assertEquals("가".repeat(500), state.mySide().equals("A") ? state.openingB() : state.openingA());
        assertNull(state.mySide().equals("A") ? state.openingA() : state.openingB());
        assertEquals(1, db.queryForObject("SELECT COUNT(*) FROM arguments", Integer.class));
    }

    @Test
    void concurrentSubmissionsAdvanceOnce() throws Exception {
        gameService.start(1, 1);
        var barrier = new CyclicBarrier(2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> {
                barrier.await();
                return submit(1, "OPENING", "first");
            });
            var second = executor.submit(() -> {
                barrier.await();
                return submit(6, "OPENING", "second");
            });
            first.get().andExpect(status().isOk());
            second.get().andExpect(status().isOk());
        }
        assertEquals(GameStage.FREE_DEBATE, gameService.current(1, 1).stage());
        assertEquals(2, db.queryForObject("SELECT COUNT(*) FROM arguments", Integer.class));
    }

    @Test
    void completedGameSurvivesFirstParticipantLeaving() {
        gameService.start(1, 1);
        db.execute("UPDATE games SET status='FINISHED', stage='CLOSING'");
        gameService.leave(1, 1, 1);
        assertEquals("FINISHED", gameService.current(1, 6).status());
        gameService.leave(1, 1, 6);
        assertEquals("CLOSED", db.queryForObject("SELECT status FROM rooms WHERE id=1", String.class));
        assertEquals("FINISHED", db.queryForObject("SELECT status FROM games", String.class));
    }

    @Test
    void rematchStartsNewGameWithAnotherRandomTopic() throws Exception {
        db.execute("UPDATE topics SET category_id=7 WHERE id=11");
        long previous = gameService.start(1, 1).topicId();
        for (int round = 1; round <= 6; round++) {
            // 판정이 끝나 방이 대기 상태로 돌아온 상황 (GameFinisher)
            db.execute("UPDATE games SET status='FINISHED', stage='CLOSING'");
            db.execute("UPDATE rooms SET status='WAITING' WHERE id=1");
            db.execute("UPDATE room_members SET is_ready=false WHERE room_id=1");
            assertEquals("FINISHED", gameService.current(1, 6).status());
            mvc.perform(post(URL).with(asUser(1))).andExpect(status().isConflict());
            db.execute("UPDATE room_members SET is_ready=true WHERE room_id=1");
            var next = gameService.start(1, 1);
            assertEquals(round + 1, next.gameId());
            assertEquals(GameStage.OPENING, next.stage());
            assertNotEquals(previous, next.topicId());
            previous = next.topicId();
        }
    }

    private void expireStage() {
        db.execute("UPDATE games SET stage_ends_at = CURRENT_TIMESTAMP");
        scheduler.tick();
    }

    @Test
    void deadlineAdvancesOnceAndResetsVotes() throws Exception {
        mvc.perform(post(URL).with(asUser(1))).andExpect(status().isOk());
        mvc.perform(put(URL + "/1/stages/OPENING/skip?agreed=true").with(asUser(1)));
        scheduler.tick();
        assertTrue(gameService.current(1, 1).mySkip());
        db.execute("UPDATE rooms SET debate_seconds=999 WHERE id=1");
        db.execute("UPDATE games SET stage_ends_at = CURRENT_TIMESTAMP");
        var deadline = gameService.current(1, 1).endsAt();
        scheduler.tick();
        gameService.expire(1);
        var game = gameService.current(1, 1);
        assertEquals("FREE_DEBATE", game.stage().name());
        assertFalse(game.mySkip());
        assertEquals(deadline.plusSeconds(180), game.endsAt());
        expireStage();
        assertEquals("CLOSING", gameService.current(1, 6).stage().name());
        expireStage();
        scheduler.tick();
        assertEquals("JUDGING", gameService.current(1, 1).status());
    }

    @Test
    void lateVoteAndStaleTimerCannotSkipTwice() throws Exception {
        mvc.perform(post(URL).with(asUser(1))).andExpect(status().isOk());
        db.execute("UPDATE games SET stage_ends_at = CURRENT_TIMESTAMP");
        mvc.perform(put(URL + "/1/stages/OPENING/skip?agreed=true").with(asUser(6)))
                .andExpect(jsonPath("$.stage").value("FREE_DEBATE"))
                .andExpect(jsonPath("$.mySkip").value(false));
        gameService.expire(1);
        assertEquals("FREE_DEBATE", gameService.current(1, 1).stage().name());
        gameService.leave(1, 1, 6);
        gameService.expire(1);
        assertEquals("CANCELLED", db.queryForObject("SELECT status FROM games", String.class));
    }

    @Test
    void missedDeadlinesCatchUpAfterRestart() throws Exception {
        mvc.perform(post(URL).with(asUser(1))).andExpect(status().isOk());
        db.execute("UPDATE games SET stage_ends_at = '2020-01-01 00:00:00'");
        scheduler.tick();
        assertEquals("JUDGING", gameService.current(1, 6).status());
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
