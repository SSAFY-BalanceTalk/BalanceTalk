package com.ssafy.domain.judgment.client.dto;

/** 8개 평가 항목. 필드 이름은 prompts/judge-system.txt의 항목 이름과 같아야 한다. */
public record Scores(
        ScoreItem logic,        // 논리성 20
        ScoreItem evidence,     // 근거의 타당성 15
        ScoreItem rebuttal,     // 반박 능력 20
        ScoreItem defense,      // 방어 능력 15
        ScoreItem consistency,  // 일관성 10
        ScoreItem persuasion,   // 설득력 10
        ScoreItem creativity,   // 창의성 5
        ScoreItem attitude      // 토론 태도 5
) {
}
