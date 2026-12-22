package com.ssafy.domain.judgment.client.dto;

import org.jspecify.annotations.Nullable;

/** AI 판정 응답. 총점과 승자는 서버에서 계산하므로 포함하지 않는다. */
public record JudgmentResult(
        Status status,
        @Nullable String errorReason,
        @Nullable PlayerEvaluation playerA,
        @Nullable PlayerEvaluation playerB,
        @Nullable KeyMoment keyMoment,
        @Nullable String judgmentSummary
) {
    public enum Status {
        SUCCESS, INSUFFICIENT_DATA
    }

    /** 토론에서 가장 결정적인 발언. speaker는 A 또는 B. */
    public record KeyMoment(String speaker, String messageId) {
    }
}
