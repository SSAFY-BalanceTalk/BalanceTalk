package com.ssafy.domain.game.service;

import com.ssafy.domain.game.mapper.GameReviewMapper;
import com.ssafy.domain.game.mapper.GameReviewMapper.Task;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.judgment.service.JudgmentService;
import com.ssafy.domain.judgment.mapper.JudgmentMapper;
import com.ssafy.domain.room.event.RoomChanged;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.game.timer.enabled", matchIfMissing = true)
public class GameReviewScheduler {
    private final GameReviewMapper games;
    private final JudgmentService judgments;
    private final SimpMessagingTemplate broker;
    private final JudgmentMapper records;
    private final ApplicationEventPublisher events;
    private final ExecutorService workers = Executors.newFixedThreadPool(4);
    private final Set<Long> running = ConcurrentHashMap.newKeySet();
    private final Set<Long> summaryFailed = ConcurrentHashMap.newKeySet();

    // 커밋된 경기만 조회한다. AI 호출은 타이머 스레드 및 경기 트랜잭션 밖에서 실행한다.
    @Scheduled(scheduler = "gameScheduler", fixedDelay = 1000)
    public void poll() {
        var tasks = games.pending();
        summaryFailed.retainAll(tasks.stream().map(Task::gameId).collect(Collectors.toSet()));
        for (Task task : tasks) {
            if ("PLAYING".equals(task.status()) && summaryFailed.contains(task.gameId())) continue;
            if (running.size() >= 4 || !running.add(task.gameId())) continue;
            workers.execute(() -> {
                try {
                    process(task);
                } catch (RuntimeException e) {
                    log.error("경기 판정 처리 오류 gameId={}", task.gameId(), e);
                } finally {
                    running.remove(task.gameId());
                }
            });
        }
    }

    @Scheduled(scheduler = "gameScheduler", fixedDelay = 60000)
    @Transactional
    public void recover() {
        // 서버 중단 등으로 남은 판정은 승자를 만들지 않고 실패 상태로 종료한다.
        for (var task : games.interrupted(Instant.now().minusSeconds(600))) {
            if (games.timeout(task.gameId()) == 1) {
                records.failJudgment(task.gameId(), "판정 처리 시간 초과");
                events.publishEvent(new RoomChanged(task.roomId(), false));
            }
        }
    }

    void process(Task task) {
        long id = task.gameId();
        if (!task.status().equals(games.status(id))) return;
        try {
            judgments.summarizeStage(id, GameStage.FREE_DEBATE);
        } catch (RuntimeException e) {
            log.warn("자유토론 요약 실패 gameId={}", id);
            summaryFailed.add(id);
        }
        if ("JUDGING".equals(task.status())) {
            for (int attempt = 1; attempt <= 2 && "JUDGING".equals(games.status(id)); attempt++) {
                try {
                    judgments.judge(id);
                    break;
                } catch (RuntimeException e) {
                    log.warn("AI 판정 실패 gameId={}, attempt={}", id, attempt);
                    if (attempt == 2) games.fail(id);
                }
            }
        }
        broker.convertAndSend("/topic/rooms/" + task.roomId(), "ROOM_CHANGED");
    }

    @PreDestroy
    public void shutdown() {
        workers.shutdownNow();
    }
}
