package com.growmighty.lectures.firstday.order.domain.exception;

import com.growmighty.lectures.firstday.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 주문 컨텍스트의 에러 코드 카탈로그.
 *
 * <p>도메인(컨텍스트)별로 에러 코드 enum 을 따로 두면:
 * ① 코드 접두사("ORDER-")로 어느 도메인의 에러인지 바로 알 수 있고
 * ② 주문 관련 에러가 이 파일 하나에 모여 관리가 쉽다.
 * (결제 도메인이라면 PaymentErrorCode("PAYMENT-001", ...) 를 만들면 된다)
 *
 * <p>에러 "코드"와 예외 "클래스"의 위치 기준이 다르다는 점에 주목:
 * <ul>
 *   <li>예외 클래스는 그것을 던지는 계층에 둔다 —
 *       InvalidOrderStatusException 은 애그리거트가 던지므로 도메인에,
 *       OrderNotFoundException 은 유스케이스가 던지므로 응용 계층에.</li>
 *   <li>에러 코드는 행위가 아니라 "주문 컨텍스트의 어휘(카탈로그)"이므로
 *       계층과 무관하게 한곳에서 관리한다. (응용 계층이 도메인의 어휘를
 *       가져다 쓰는 것은 의존성 방향상 자연스럽다: application → domain)</li>
 * </ul>
 */
@Getter
@RequiredArgsConstructor
public enum OrderErrorCode implements ErrorCode {

    ORDER_NOT_FOUND("ORDER-001", "주문을 찾을 수 없습니다", 404),
    INVALID_ORDER_STATUS("ORDER-002", "처리할 수 없는 주문 상태입니다", 409);

    private final String code;
    private final String message;
    private final int status;
}
