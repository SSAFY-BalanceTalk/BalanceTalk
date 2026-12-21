package com.ssafy.domain.room.dto;

public record RoomMemberResponse(
        Long userId,
        String nickname,
        int seatNo,
        boolean host,
        boolean ready
) {

}
