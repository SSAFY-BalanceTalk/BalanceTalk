package com.ssafy.domain.room.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RoomCreateRequest(
        @NotBlank @Size(min = 2, max = 30) String title,
        @NotNull @Positive Long categoryId,
        @Positive Long selectedTopicId,
        @Positive Integer openingSeconds,
        @Positive Integer debateSeconds,
        @Positive Integer closingSeconds,
        String visibility,
        String password
) {
    public RoomCreateRequest {
        visibility = visibility == null ? "PUBLIC" : visibility;
        title = title == null ? null : title.strip();
        openingSeconds = openingSeconds == null ? 60 : openingSeconds;
        debateSeconds = debateSeconds == null ? 180 : debateSeconds;
        closingSeconds = closingSeconds == null ? 60 : closingSeconds;
    }
}
