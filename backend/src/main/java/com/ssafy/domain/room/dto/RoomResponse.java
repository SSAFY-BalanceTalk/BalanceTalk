package com.ssafy.domain.room.dto;

import java.util.List;

public record RoomResponse(
        Long roomId,
        Long hostUserId,
        Long categoryId,
        Long selectedTopicId,
        String title,
        String visibility,
        String inviteCode,
        String status,
        int openingSeconds,
        int debateSeconds,
        int closingSeconds,
        List<RoomMemberResponse> members
) {

}
