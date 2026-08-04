package com.growmighty.lectures.firstday.common.exception;

import lombok.Getter;

/**
 * 비즈니스 예외의 최상위 클래스.
 *
 * <p>모든 도메인 예외는 이 클래스를 상속한다.
 * 예: {@code OrderNotFoundException extends BusinessException}
 *
 * <p>효과:
 * ① GlobalExceptionHandler 가 이 타입 "하나만" 잡으면 모든 도메인 예외가 처리된다.
 * ② 예외가 자신의 ErrorCode 를 들고 다니므로, 핸들러는 새 예외가 추가돼도 수정할 필요가 없다.
 * ③ "시스템 예외(NPE 등)"와 "비즈니스 규칙 위반"이 타입으로 구분된다.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    /** 에러 코드의 기본 메시지를 그대로 사용 */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    /** 상황에 맞는 상세 메시지를 덧붙이고 싶을 때 */
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
