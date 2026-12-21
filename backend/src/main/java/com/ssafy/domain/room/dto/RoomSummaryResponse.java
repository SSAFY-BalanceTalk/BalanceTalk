package com.ssafy.domain.room.dto;

public record RoomSummaryResponse(
        Long roomId,
        Long categoryId,
        String title,
        String status,
        int openingSeconds,
        int debateSeconds,
        int closingSeconds,
        String hostNickname,
        int memberCount,
        String visibility
) {}
