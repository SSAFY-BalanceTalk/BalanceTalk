package com.ssafy.domain.judgment.service;

import com.ssafy.domain.judgment.client.dto.JudgmentResult;

/** 승자까지 정해진 최종 판정. result는 메시지 ID 검사를 마친 AI 응답이다. */
public record Verdict(String winnerSide, int scoreA, int scoreB, JudgmentResult result) {

    public int winnerScore() {
        return "A".equals(winnerSide) ? scoreA : scoreB;
    }
}
