package com.ssafy.domain.game.dto;

import java.util.List;

/** 최종 AI 판정에 필요한 경기 전체 데이터. messages는 시간순이고, 없으면 빈 리스트 */
public record GameJudgmentData(
        Long gameId,
        Long topicId,
        String question,
        String assumptions,
        String sideALabel,
        String sideBLabel,
        PlayerDebateData playerA,
        PlayerDebateData playerB,
        List<DebateMessage> messages
) {
}
