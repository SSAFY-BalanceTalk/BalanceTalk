package com.ssafy.domain.judgment.dto;

import com.ssafy.domain.judgment.model.Judgment;

public record JudgmentResponse(
        Long gameId,
        String winnerSide,      // "A" 또는 "B"
        int scoreA,
        int scoreB,
        String reason           // 종합 평가
) {
    /** 완료된 판정만 변환할 수 있다. */
    public static JudgmentResponse from(Judgment judgment) {
        return new JudgmentResponse(judgment.getGameId(), judgment.getWinnerSide(),
                judgment.getScoreA(), judgment.getScoreB(), judgment.getSummary());
    }
}
