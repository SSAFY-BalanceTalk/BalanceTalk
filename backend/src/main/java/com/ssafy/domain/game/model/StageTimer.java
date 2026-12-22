package com.ssafy.domain.game.model;

import java.time.Instant;

public record StageTimer(long gameId, GameStage stage, Instant endsAt, Instant serverTime,
                         int debateSeconds, int closingSeconds) {
    public boolean expired() {
        return !endsAt.isAfter(serverTime);
    }
}
