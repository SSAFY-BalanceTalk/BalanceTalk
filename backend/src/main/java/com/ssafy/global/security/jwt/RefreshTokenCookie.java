package com.ssafy.global.security.jwt;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** Refresh Token 쿠키. 자바스크립트가 읽을 수 없고 /api/auth 요청에만 실린다. */
@Component
public class RefreshTokenCookie {
    public static final String NAME = "refreshToken";

    private final Duration expiration;
    private final boolean secure;

    public RefreshTokenCookie(@Value("${jwt.refresh-token-expiration}") Duration expiration,
                              @Value("${app.cookie-secure}") boolean secure) {
        this.expiration = expiration;
        this.secure = secure;
    }

    public ResponseCookie create(String token) {
        return build(token, expiration);
    }

    public ResponseCookie expire() {
        return build("", Duration.ZERO);
    }

    private ResponseCookie build(String value, Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
    }
}
