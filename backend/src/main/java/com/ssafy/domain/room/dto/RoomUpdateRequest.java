package com.ssafy.domain.room.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RoomUpdateRequest(
        @NotBlank @Size(min = 2, max = 30) String title,
        @NotNull @Positive Long categoryId,
        @Positive Long selectedTopicId,
        @NotNull @Positive Integer openingSeconds,
        @NotNull @Positive Integer debateSeconds,
        @NotNull @Positive Integer closingSeconds
) {
    public RoomUpdateRequest {
        title = title == null ? null : title.strip();
    }
}
