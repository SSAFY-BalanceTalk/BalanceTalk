package com.ssafy.domain.judgment.client.dto;

import org.jspecify.annotations.Nullable;

import java.util.List;

/** 평가 항목 하나의 결과. 반박·방어는 평가할 기회가 없었다면 score가 null이다. */
public record ScoreItem(
        String reason,
        @Nullable Integer score,
        List<String> evidenceMessageIds
) {
}
