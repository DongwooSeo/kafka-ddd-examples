package com.growmighty.lectures.firstday.common.exception;

/**
 * 에러 코드 계약.
 *
 * <p>각 도메인(서비스)이 자기만의 에러 코드 enum 을 만들어 이 인터페이스를 구현한다.
 * 예: 주문 도메인의 {@code OrderErrorCode}, 결제 도메인의 {@code PaymentErrorCode}.
 * → 에러 코드가 한 파일에 전부 모여 비대해지는 것을 막고, 도메인별로 관리한다.
 *
 * <p>status 를 스프링의 HttpStatus 타입이 아닌 int 로 둔 이유:
 * 이 인터페이스는 도메인 계층의 enum 이 구현하므로, 프레임워크 타입에
 * 의존하지 않도록 "HTTP 상태 숫자"라는 사실만 남겼다.
 */
public interface ErrorCode {

    /** 클라이언트가 분기 처리에 쓰는 고유 코드. 예: "ORDER-001" */
    String getCode();

    /** 기본 에러 메시지 */
    String getMessage();

    /** HTTP 상태 코드 숫자. 예: 404 */
    int getStatus();
}
