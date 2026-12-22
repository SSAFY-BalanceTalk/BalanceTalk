package com.ssafy.domain.judgment.client.dto;

import org.jspecify.annotations.Nullable;

/** 참가자 한 명의 평가 결과. */
public record PlayerEvaluation(
        Scores scores,
        String strength,
        String improvement,
        @Nullable String bestMessageId
) {
}
