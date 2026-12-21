package com.ssafy.domain.room.dto;

import java.util.List;

public record RoomDetailResponse(
        Long roomId,
        Long categoryId,
        String title,
        String status,
        int openingSeconds,
        int debateSeconds,
        int closingSeconds,
        List<RoomMemberResponse> members
) {}
