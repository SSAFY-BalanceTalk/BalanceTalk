package com.ssafy.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "로그인이 만료되었습니다. 다시 로그인해 주세요."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),
    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "카테고리를 찾을 수 없습니다."),
    TOPIC_NOT_FOUND(HttpStatus.NOT_FOUND, "주제를 찾을 수 없습니다."),
    TOPIC_NOT_AVAILABLE(HttpStatus.CONFLICT, "이 카테고리에 사용할 수 있는 주제가 없습니다."),
    INVALID_IMAGE(HttpStatus.BAD_REQUEST, "JPG, PNG, WebP 이미지만 올릴 수 있습니다."),
    SUGGESTION_NOT_FOUND(HttpStatus.NOT_FOUND, "제안을 찾을 수 없습니다."),
    SUGGESTION_ALREADY_REVIEWED(HttpStatus.CONFLICT, "이미 검토한 제안입니다."),
    TOO_MANY_SUGGESTIONS(HttpStatus.CONFLICT, "검토를 기다리는 제안이 5개예요. 검토가 끝나면 다시 제안해 주세요.");

    private final HttpStatus status;
    private final String message;
}
