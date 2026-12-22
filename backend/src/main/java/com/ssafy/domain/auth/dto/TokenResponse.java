package com.ssafy.domain.auth.dto;

/** Refresh Token은 HttpOnly 쿠키로만 주고받으므로 본문에 넣지 않는다. */
public record TokenResponse(
        String accessToken
) {
}
