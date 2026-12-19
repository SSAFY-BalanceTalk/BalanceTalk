package com.ssafy.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserNicknameRequest(
        @NotBlank
        @Size(min = 2, max = 12)
        String nickname
) {
}