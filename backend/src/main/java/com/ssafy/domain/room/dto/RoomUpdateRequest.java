package com.ssafy.domain.room.dto;

public record RoomUpdateRequest(
        String title,
        Long categoryId,
        String visibility,
        int openingSeconds,
        int debateSeconds,
        int closingSeconds
) {

}
