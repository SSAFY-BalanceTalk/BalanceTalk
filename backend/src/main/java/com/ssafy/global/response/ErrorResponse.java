package com.ssafy.global.response;

/** 모든 API의 실패 응답 본문. code는 ErrorCode 이름이거나 HTTP 상태 이름이다. */
public record ErrorResponse(
        int status,
        String code,
        String message
) {
}
