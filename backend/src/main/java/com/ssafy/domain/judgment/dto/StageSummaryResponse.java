package com.ssafy.domain.judgment.dto;

import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.judgment.model.StageSummary;

public record StageSummaryResponse(
        Long gameId,
        GameStage stage,
        String summaryA,
        String summaryB
) {
    public static StageSummaryResponse from(StageSummary summary) {
        return new StageSummaryResponse(summary.getGameId(), summary.getStage(),
                summary.getSummaryA(), summary.getSummaryB());
    }
}
