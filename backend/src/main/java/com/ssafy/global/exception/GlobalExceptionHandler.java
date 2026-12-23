package com.ssafy.global.exception;

import com.ssafy.global.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * REST API의 예외를 ErrorResponse 하나의 형식으로 바꾼다.
 * 잘못된 요청 본문, 없는 주소, ResponseStatusException 등은 부모 클래스가 상태 코드를 정한다.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        ErrorCode code = e.getErrorCode();
        return ResponseEntity.status(code.getStatus())
                .body(new ErrorResponse(code.getStatus().value(), code.name(), code.getMessage()));
    }

    /** 인증과 권한 예외는 Spring Security가 401, 403으로 처리하도록 그대로 넘긴다. */
    @ExceptionHandler({AuthenticationException.class, AccessDeniedException.class})
    public void passToSecurity(RuntimeException e) {
        throw e;
    }

    /** 예상하지 못한 오류. 원인은 로그에만 남기고 클라이언트에는 알리지 않는다. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("처리하지 못한 예외", e);
        return ResponseEntity.internalServerError().body(errorOf(HttpStatus.INTERNAL_SERVER_ERROR, null));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(
                e, errorOf(status, messageOf(e)), headers, status, request);
        if (response != null && status.is5xxServerError()) {
            log.error("서버 오류 응답 {}", status.value(), e);
        }
        return response;
    }

    private static String messageOf(Exception e) {
        if (e instanceof MethodArgumentNotValidException invalid) {
            return invalid.getBindingResult().getAllErrors().stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .findFirst().orElse(null);
        }
        return e instanceof ResponseStatusException status ? status.getReason() : null;
    }

    private static ErrorResponse errorOf(HttpStatusCode status, String message) {
        HttpStatus known = HttpStatus.resolve(status.value());
        String code = known == null ? "ERROR" : known.name();
        return new ErrorResponse(status.value(), code, message != null ? message : defaultMessage(status));
    }

    private static String defaultMessage(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "요청 내용을 확인해 주세요.";
            case 401 -> "로그인이 필요합니다.";
            case 403 -> "권한이 없습니다.";
            case 404 -> "요청한 대상을 찾을 수 없습니다.";
            case 409 -> "지금은 처리할 수 없는 요청입니다.";
            case 413 -> "이미지 용량이 너무 큽니다. 한 장에 5MB까지 올릴 수 있습니다.";
            default -> status.is5xxServerError()
                    ? "서버에서 문제가 생겼습니다. 잠시 후 다시 시도해 주세요."
                    : "요청을 처리할 수 없습니다.";
        };
    }
}
