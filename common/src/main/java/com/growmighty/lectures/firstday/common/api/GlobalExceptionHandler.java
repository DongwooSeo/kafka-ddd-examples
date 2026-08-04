package com.growmighty.lectures.firstday.common.api;

import com.growmighty.lectures.firstday.common.exception.BusinessException;
import com.growmighty.lectures.firstday.common.exception.CommonErrorCode;
import com.growmighty.lectures.firstday.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 예외 → 공통 에러 응답 변환기 (모든 서비스 공용).
 *
 * <p>도메인/응용 계층은 예외를 "던질" 뿐, HTTP 를 모른다.
 * 예외를 상태코드/에러코드로 번역하는 일은 이 핸들러 한곳에서만 일어난다.
 *
 * <p>BusinessException 도입 효과:
 * 각 도메인이 새 예외(예: OrderNotFoundException)를 추가해도
 * 이 핸들러는 수정할 필요가 없다 — 예외가 자신의 ErrorCode 를 들고 오기 때문.
 *
 * <p>주의: 이 클래스는 각 서비스의 기본 스캔 범위 밖에 있으므로,
 * 각 Application 클래스에서 scanBasePackages 로 공통 패키지까지 스캔해야 활성화된다.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 모든 비즈니스 예외 — 예외가 들고 온 ErrorCode 대로 응답 */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        log.warn("[비즈니스 예외] code={}, message={}", errorCode.getCode(), e.getMessage());
        return ResponseEntity.status(errorCode.getStatus())
                .body(ApiResponse.error(errorCode, e.getMessage()));
    }

    /** @Valid 검증 실패 → 400 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse(CommonErrorCode.INVALID_REQUEST.getMessage());
        return ResponseEntity.status(CommonErrorCode.INVALID_REQUEST.getStatus())
                .body(ApiResponse.error(CommonErrorCode.INVALID_REQUEST, message));
    }

    /** 그 외 예상 못 한 시스템 예외 → 500 (내부 사정은 감추고 일반 메시지만) */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception e) {
        log.error("처리되지 않은 예외 발생", e);
        return ResponseEntity.status(CommonErrorCode.INTERNAL_ERROR.getStatus())
                .body(ApiResponse.error(CommonErrorCode.INTERNAL_ERROR));
    }
}
