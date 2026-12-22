package com.ssafy.global.exception;

import lombok.Getter;

/** 서비스 규칙에 어긋난 요청. 상태 코드와 문구는 ErrorCode에서 정한다. */
@Getter
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
