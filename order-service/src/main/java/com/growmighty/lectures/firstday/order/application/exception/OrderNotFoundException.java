package com.growmighty.lectures.firstday.order.application.exception;

import com.growmighty.lectures.firstday.common.exception.BusinessException;
import com.growmighty.lectures.firstday.order.domain.exception.OrderErrorCode;

/**
 * 응용 계층 예외: 유스케이스를 진행할 전제조건(주문 존재)이 충족되지 않았다.
 *
 * <p>이 예외가 "도메인"이 아니라 "응용 계층"에 있는 이유:
 * <ul>
 *   <li>Order 애그리거트는 이 예외를 던질 수 없다 — 애그리거트가 존재해야
 *       메서드를 호출할 수 있는데, "없음"은 그 이전의 문제이기 때문.</li>
 *   <li>"없으면 실패"는 유스케이스의 결정이다. OrderRepository.findById() 가
 *       Optional 을 반환하는 이유가 그것 — "없을 수도 있다"는 사실만 전달하고,
 *       그것을 예외로 볼지는 호출자(유스케이스)가 정한다.
 *       ("없으면 새로 만든다"는 유스케이스라면 같은 empty 가 예외가 아니다)</li>
 * </ul>
 *
 * <p>비교: 상태 전이 규칙 위반(InvalidOrderStatusException)은 애그리거트
 * "내부에서" 던져지므로 도메인 예외다. 구분 질문은 하나 —
 * "애그리거트가 던질 수 있는 예외인가?"
 */
public class OrderNotFoundException extends BusinessException {

    public OrderNotFoundException(Long orderId) {
        super(OrderErrorCode.ORDER_NOT_FOUND, "주문을 찾을 수 없습니다. orderId=" + orderId);
    }
}
