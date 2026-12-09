package com.ssafy.domain.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}