package com.ssafy.domain.judgment.service;

import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.judgment.dto.JudgmentResponse;
import com.ssafy.domain.judgment.dto.StageSummaryResponse;

/**
 * 게임 진행 중에 게임 서비스가 호출한다.
 * AI 응답을 기다리느라 오래 걸리므로, 게임 상태를 커밋한 뒤 트랜잭션 밖에서 비동기로 호출해야 한다.
 */
public interface JudgmentService {

    /** 자유토론을 참가자별 한 줄로 요약하고 저장한다. FREE_DEBATE만 지원한다. */
    StageSummaryResponse summarizeStage(long gameId, GameStage stage);

    /** 승자를 판정해 저장하고 승자에게 카드를 준다. 기권·취소된 경기에는 호출하지 않는다. */
    JudgmentResponse judge(long gameId);
}
