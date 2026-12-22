package com.ssafy.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserNicknameRequest(
        @NotBlank(message = "닉네임을 입력해 주세요.")
        @Size(min = 2, max = 12, message = "닉네임은 2~12자로 입력해 주세요.")
        String nickname
) {
    // 길이 검사 전에 앞뒤 공백을 제거한다.
    public UserNicknameRequest {
        nickname = nickname == null ? null : nickname.strip();
    }
}
