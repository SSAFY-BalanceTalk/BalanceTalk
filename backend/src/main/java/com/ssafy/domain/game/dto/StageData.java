package com.ssafy.domain.game.dto;

import com.ssafy.domain.game.model.GameStage;

import java.util.List;

/** 단계별 요약에 필요한 데이터. 변론은 argumentA/B, 자유토론은 messages에 담긴다. */
public record StageData(
        Long gameId,
        GameStage stage,
        String question,
        String assumptions,
        String sideALabel,
        String sideBLabel,
        Long playerAId,
        Long playerBId,
        String argumentA,
        String argumentB,
        List<DebateMessage> messages
) {
}
