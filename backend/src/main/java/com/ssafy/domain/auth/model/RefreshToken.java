package com.ssafy.domain.auth.model;

import java.time.LocalDateTime;

/** DB에는 토큰 원문 대신 SHA-256 해시만 저장한다. */
public record RefreshToken(
        long userId,
        String tokenHash,
        LocalDateTime expiresAt
) {
}
