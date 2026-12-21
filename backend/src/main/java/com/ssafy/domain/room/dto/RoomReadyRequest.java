package com.ssafy.domain.room.dto;

import jakarta.validation.constraints.NotNull;

public record RoomReadyRequest(
        @NotNull Boolean ready
) {

}
