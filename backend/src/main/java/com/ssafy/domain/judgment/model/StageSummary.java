package com.ssafy.domain.judgment.model;

import com.ssafy.domain.game.model.GameStage;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 단계별 AI 요약. 지금은 자유토론(FREE_DEBATE)만 저장한다. */
@Getter
@NoArgsConstructor
public class StageSummary {
    private long id;
    private long gameId;
    private GameStage stage;
    private String summaryA;
    private String summaryB;
    private LocalDateTime createdAt;

    public static StageSummary of(long gameId, GameStage stage, String summaryA, String summaryB) {
        StageSummary summary = new StageSummary();
        summary.gameId = gameId;
        summary.stage = stage;
        summary.summaryA = summaryA;
        summary.summaryB = summaryB;
        return summary;
    }
}
