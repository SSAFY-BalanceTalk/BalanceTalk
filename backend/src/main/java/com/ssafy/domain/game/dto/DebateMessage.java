package com.ssafy.domain.game.dto;

import java.time.LocalDateTime;

/** 자유토론 채팅 한 건. side는 "A" 또는 "B" */
public record DebateMessage(
        Long messageId,
        String side,
        String content,
        LocalDateTime createdAt
) {
}
