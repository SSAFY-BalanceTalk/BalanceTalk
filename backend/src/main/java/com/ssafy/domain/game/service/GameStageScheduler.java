package com.ssafy.domain.game.service;

import com.ssafy.domain.game.mapper.GameMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.game.timer.enabled", matchIfMissing = true)
public class GameStageScheduler {
    private final GameMapper games;
    private final GameService service;

    // DB 잠금 대기가 WebSocket heartbeat를 지연시키지 않도록 분리한다.
    @Bean
    public static ThreadPoolTaskScheduler gameScheduler() {
        var scheduler = new ThreadPoolTaskScheduler();
        scheduler.setThreadNamePrefix("game-stage-");
        return scheduler;
    }

    @Scheduled(scheduler = "gameScheduler", fixedDelayString = "${app.game.timer.interval-ms:1000}")
    public void tick() {
        for (long roomId : games.expiredRooms()) {
            try {
                service.expire(roomId);
            } catch (RuntimeException error) {
                log.error("게임 단계 전환 실패 roomId={}", roomId, error);
            }
        }
    }
}
