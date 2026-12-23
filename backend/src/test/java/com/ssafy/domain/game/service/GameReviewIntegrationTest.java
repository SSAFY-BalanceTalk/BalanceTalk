package com.ssafy.domain.game.service;

import com.ssafy.domain.card.service.CardService;
import com.ssafy.domain.game.controller.GameReviewController;
import com.ssafy.domain.room.service.RoomService;
import com.ssafy.domain.game.mapper.GameReviewMapper;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.judgment.client.dto.DebateSummary;
import com.ssafy.domain.judgment.client.dto.JudgmentResult;
import com.ssafy.domain.judgment.service.*;
import com.ssafy.domain.judgment.mapper.JudgmentMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "app.game.timer.enabled=false", "spring.datasource.url=jdbc:h2:mem:review;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
        "spring.datasource.password=", "spring.security.oauth2.client.registration.google.client-id=test",
        "spring.security.oauth2.client.registration.google.client-secret=test",
        "jwt.secret=game-review-integration-test-only-123456789", "app.frontend-url=http://localhost:5173",
        "spring.ai.openai.base-url=http://localhost:9999", "spring.ai.openai.api-key=test"
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GameReviewIntegrationTest {
    @Autowired JudgmentMapper records;
    @Autowired RoomService rooms;
    @Autowired JdbcTemplate db;
    @Autowired GameReviewMapper games;
    @Autowired GameQueryService query;
    @Autowired GameReviewController controller;
    @Autowired JudgmentService service;
    @Autowired CardService cards;
    @Autowired GameFinisher finisher;
    @Autowired SimpMessagingTemplate broker;
    @MockitoBean DebateJudge judge;
    @MockitoBean DebateSummarizer summarizer;
    GameReviewScheduler scheduler;

    @BeforeAll
    void schema() {
        db.execute("""
                CREATE TABLE users(id BIGINT PRIMARY KEY, nickname VARCHAR, provider VARCHAR, provider_id VARCHAR, email VARCHAR,
                    profile_image_url VARCHAR, role VARCHAR, status VARCHAR DEFAULT 'ACTIVE',
                    created_at TIMESTAMP, updated_at TIMESTAMP, deleted_at TIMESTAMP);
                CREATE TABLE rooms(id BIGINT PRIMARY KEY, status VARCHAR, closed_at TIMESTAMP);
                CREATE TABLE room_members(id BIGINT PRIMARY KEY, room_id BIGINT, user_id BIGINT,
                    seat_no INT, is_host BOOLEAN, is_ready BOOLEAN);
                CREATE TABLE games(id BIGINT PRIMARY KEY, room_id BIGINT, status VARCHAR(20), stage VARCHAR(20),
                    topic_id BIGINT, question VARCHAR, assumptions VARCHAR, side_a_label VARCHAR, side_b_label VARCHAR, stage_ends_at TIMESTAMP);
                CREATE TABLE topics(id BIGINT, category_id BIGINT, question VARCHAR, assumptions VARCHAR,
                    side_a_label VARCHAR, side_b_label VARCHAR, side_a_image_url VARCHAR, side_b_image_url VARCHAR,
                    status VARCHAR, created_at TIMESTAMP, updated_at TIMESTAMP);
                CREATE TABLE categories(id BIGINT, name VARCHAR);
                CREATE TABLE game_players(game_id BIGINT, user_id BIGINT, side CHAR);
                CREATE TABLE arguments(game_id BIGINT, user_id BIGINT, stage VARCHAR, content VARCHAR);
                CREATE TABLE chat_messages(id BIGINT, game_id BIGINT, user_id BIGINT, content VARCHAR, created_at TIMESTAMP);
                CREATE TABLE game_stage_summaries(id BIGINT AUTO_INCREMENT PRIMARY KEY, game_id BIGINT, stage VARCHAR,
                    summary_a VARCHAR, summary_b VARCHAR, created_at TIMESTAMP, UNIQUE(game_id,stage));
                CREATE TABLE judgments(id BIGINT AUTO_INCREMENT PRIMARY KEY, game_id BIGINT UNIQUE, status VARCHAR,
                    winner_side VARCHAR, winner_user_id BIGINT, score_a INT, score_b INT, summary VARCHAR, detail VARCHAR,
                    error_reason VARCHAR, created_at TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
                CREATE TABLE collected_cards(id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT, game_id BIGINT UNIQUE,
                    topic_id BIGINT, category_name VARCHAR, topic_question VARCHAR, my_claim VARCHAR, opponent_claim VARCHAR, opponent_nickname VARCHAR,
                    my_claim_image_url VARCHAR, score INT, opening_argument VARCHAR, ai_summary VARCHAR, closing_argument VARCHAR,
                    acquired_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
                """);
    }

    @BeforeEach
    void setup() {
        scheduler = new GameReviewScheduler(games, service, broker, records, finisher);
        db.execute("""
                DELETE FROM room_members;
                DELETE FROM rooms;
                DELETE FROM users;
                INSERT INTO users(id,nickname) VALUES(21,'guest'),(22,'host');
                INSERT INTO rooms VALUES(10,'PLAYING',NULL);
                INSERT INTO room_members VALUES(101,10,21,1,false,true),(102,10,22,2,true,true);
                DELETE FROM collected_cards;
                DELETE FROM game_stage_summaries;
                DELETE FROM judgments;
                DELETE FROM chat_messages;
                DELETE FROM arguments;
                DELETE FROM game_players;
                DELETE FROM categories;
                DELETE FROM topics;
                DELETE FROM games;
                INSERT INTO games VALUES(1,10,'PLAYING','CLOSING',3,'Question',NULL,'Left','Right',CURRENT_TIMESTAMP);
                INSERT INTO topics(id,category_id,status) VALUES(3,4,'ACTIVE');
                INSERT INTO categories VALUES(4,'Cat');
                INSERT INTO game_players VALUES(1,21,'B'),(1,22,'A');
                INSERT INTO arguments VALUES(1,22,'OPENING','open A'),(1,21,'CLOSING','close B');
                INSERT INTO chat_messages VALUES(9,1,21,'second',CURRENT_TIMESTAMP),(5,1,22,'first',CURRENT_TIMESTAMP);
                """);
        when(summarizer.summarize(any())).thenReturn(new DebateSummary("summary A", "summary B"));
    }

    @AfterEach
    void stop() {
        scheduler.shutdown();
    }

    private Verdict verdict() {
        return new Verdict("A", 80, 70, new JudgmentResult(JudgmentResult.Status.SUCCESS,
                null, null, null, null, "reason"));
    }

    private void assertBackInWaitingRoom() {
        assertEquals("WAITING", db.queryForObject("SELECT status FROM rooms WHERE id=10", String.class));
        assertEquals(2, db.queryForObject(
                "SELECT COUNT(*) FROM room_members WHERE room_id=10 AND NOT is_ready", Integer.class));
        assertTrue(db.queryForObject("SELECT is_host FROM room_members WHERE id=102", Boolean.class));
    }

    @Test
    void readsRoleAndChronologyAndSharesOneSavedResult() {
        var data = query.getJudgmentData(1);
        assertEquals(22L, data.playerA().userId());
        assertNull(data.playerA().closingArgument());
        assertEquals("close B", data.playerB().closingArgument());
        assertEquals(List.of(5L, 9L), data.messages().stream().map(m -> m.messageId()).toList());
        var stage = query.getStageData(1, GameStage.FREE_DEBATE);
        assertNull(stage.argumentA());
        assertEquals("A", stage.messages().getFirst().side());
        assertEquals("open A", query.getStageData(1, GameStage.OPENING).argumentA());
        scheduler.process(games.pending().getFirst());
        assertEquals("summary A", controller.review(1, 21L).summary().summaryA());
        db.execute("UPDATE games SET status='JUDGING'");
        when(judge.judge(any())).thenReturn(verdict());
        var task = games.pending().getFirst();
        scheduler.process(task);
        scheduler.process(task);
        assertEquals("FINISHED", games.status(1));
        assertBackInWaitingRoom();
        var review = controller.review(1, 21L);
        assertEquals("A", review.result().winnerSide());
        assertEquals(review, controller.review(1, 22L));
        assertThrows(ResponseStatusException.class, () -> controller.review(1, 23L));
        db.execute("UPDATE users SET nickname='renamed' WHERE id=21");
        assertEquals("guest", cards.getMyCards(22).getFirst().opponentNickname());
        verify(judge).judge(any());
        verify(summarizer).summarize(any());
    }

    @Test
    void interruptedJudgmentFailsWithoutCard() {
        db.execute("UPDATE games SET status='JUDGING'");
        db.execute("INSERT INTO judgments(game_id,status,updated_at) VALUES(1,'PROCESSING','2020-01-01 00:00:00')");
        scheduler.recover();
        assertEquals("JUDGMENT_FAILED", games.status(1));
        assertEquals("FAILED", records.getJudgmentByGameId(1).getStatus().name());
        assertBackInWaitingRoom();
        assertTrue(games.pending().isEmpty());
        verifyNoInteractions(judge);
    }

    @Test
    void retriesWithoutInventingWinner() {
        db.execute("UPDATE games SET status='JUDGING'");
        when(judge.judge(any())).thenThrow(new IllegalStateException("unavailable"));
        scheduler.process(games.pending().getFirst());
        verify(judge, times(2)).judge(any());
        assertEquals("JUDGMENT_FAILED", games.status(1));
        assertBackInWaitingRoom();
        assertNull(controller.review(1, 21L).result());
        assertEquals(0, db.queryForObject("SELECT COUNT(*) FROM collected_cards", Integer.class));
    }

    @Test
    void disconnectAfterJudgmentPreservesCardAndResult() {
        db.execute("UPDATE games SET status='JUDGING'");
        when(judge.judge(any())).thenReturn(verdict());
        scheduler.process(games.pending().getFirst());
        rooms.leaveIfDisconnected(22, 10, 102);
        assertEquals("FINISHED", games.status(1));
        assertEquals("A", controller.review(1, 21L).result().winnerSide());
        assertEquals(22L, db.queryForObject("SELECT user_id FROM collected_cards", Long.class));
        rooms.leaveIfDisconnected(21, 10, 101);
        assertEquals("CLOSED", db.queryForObject("SELECT status FROM rooms WHERE id=10", String.class));
        assertEquals("FINISHED", games.status(1));
    }

    @Test
    void leaveRequestedDuringJudgingStillWorksAfterResult() {
        db.execute("UPDATE games SET status='JUDGING'");
        when(judge.judge(any())).thenReturn(verdict());
        scheduler.process(games.pending().getFirst());
        rooms.leaveGame(22, 10, 1);
        assertEquals("FINISHED", games.status(1));
        assertEquals("WAITING", db.queryForObject("SELECT status FROM rooms WHERE id=10", String.class));
        assertTrue(db.queryForObject("SELECT is_host FROM room_members WHERE id=101", Boolean.class));
        assertThrows(ResponseStatusException.class, () -> rooms.leaveGame(21, 10, 99));
    }

    @Test
    void cancellationDuringAiCallPreventsCard() {
        db.execute("UPDATE games SET status='JUDGING'");
        when(judge.judge(any())).thenAnswer(call -> {
            rooms.leaveIfDisconnected(22, 10, 102);
            return verdict();
        });
        scheduler.process(games.pending().getFirst());
        assertEquals("CANCELLED", games.status(1));
        assertEquals("WAITING", db.queryForObject("SELECT status FROM rooms WHERE id=10", String.class));
        assertTrue(db.queryForObject("SELECT is_host AND NOT is_ready FROM room_members WHERE id=101", Boolean.class));
        assertNull(controller.review(1, 21L).result());
        assertEquals(0, db.queryForObject("SELECT COUNT(*) FROM collected_cards", Integer.class));
    }
}
