package com.ssafy.domain.user.dto;

public record UserResponse(
        Long userId,
        String email,
        String nickname,
        boolean nicknameConfigured,
        String role // USER / ADMIN
) {
}