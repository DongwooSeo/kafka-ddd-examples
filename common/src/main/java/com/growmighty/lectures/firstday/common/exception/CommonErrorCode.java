package com.growmighty.lectures.firstday.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 특정 도메인에 속하지 않는 공통 에러 코드.
 * (도메인 에러 코드는 각 서비스의 domain/exception 패키지에 있다)
 */
@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    INVALID_REQUEST("COMMON-001", "요청 값이 올바르지 않습니다", 400),
    INTERNAL_ERROR("COMMON-002", "일시적인 오류가 발생했습니다", 500);

    private final String code;
    private final String message;
    private final int status;
}
