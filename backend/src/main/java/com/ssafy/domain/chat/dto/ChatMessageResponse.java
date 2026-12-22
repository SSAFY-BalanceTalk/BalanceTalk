package com.ssafy.domain.chat.dto;

import java.time.Instant;

public record ChatMessageResponse(long gameId, long messageId, String clientMessageId,
                                  String side, String content, Instant createdAt) {}
