package com.ssafy.domain.judgment.dto;

import com.ssafy.domain.judgment.client.dto.JudgmentResult.KeyMoment;
import com.ssafy.domain.judgment.client.dto.PlayerEvaluation;
import com.ssafy.domain.judgment.service.Verdict;

/** 결과 화면에 필요한 판정 전체 내용 */
public record JudgmentDetailResponse(
        String winnerSide,
        int scoreA,
        int scoreB,
        String reason,
        PlayerEvaluation playerA,
        PlayerEvaluation playerB,
        KeyMoment keyMoment
) {
    public static JudgmentDetailResponse from(Verdict verdict) {
        var result = verdict.result();
        return new JudgmentDetailResponse(verdict.winnerSide(), verdict.scoreA(), verdict.scoreB(),
                result.judgmentSummary(), result.playerA(), result.playerB(), result.keyMoment());
    }
}
