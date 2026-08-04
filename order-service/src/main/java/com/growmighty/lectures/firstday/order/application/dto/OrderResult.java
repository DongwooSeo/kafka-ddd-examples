package com.growmighty.lectures.firstday.order.application.dto;

import com.growmighty.lectures.firstday.order.domain.model.Order;
import com.growmighty.lectures.firstday.order.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 응용 계층의 "출력 모델" — 유스케이스 실행 결과.
 *
 * <p>계층별 DTO 흐름:
 * <pre>
 *  [표현]  OrderCreateRequest ──▶ [응용] CreateOrderCommand ──▶ [도메인] Order
 *  [표현]  OrderResponse      ◀── [응용] OrderResult        ◀── [도메인] Order
 * </pre>
 *
 * <p>유스케이스가 애그리거트(Order)를 그대로 반환하지 않는 이유:
 * 애그리거트가 표현 계층까지 흘러나가면 컨트롤러/뷰에서
 * {@code order.requestCancel()} 같은 도메인 메서드를 호출할 수 있게 되고,
 * 트랜잭션 밖에서의 지연 로딩 문제도 생긴다. 결과는 항상 불변 DTO로 변환해 내보낸다.
 *
 * <p>여기서는 도메인 타입(OrderStatus)을 그대로 써도 된다 —
 * 응용 계층은 도메인을 아는 계층이기 때문이다. (표현 계층 DTO에서 문자열로 바뀐다)
 */
public record OrderResult(
        Long orderId,
        String productName,
        BigDecimal amount,
        OrderStatus status,
        LocalDateTime orderedAt
) {

    public static OrderResult from(Order order) {
        return new OrderResult(
                order.getId(),
                order.getProductName(),
                order.getAmount(),
                order.getStatus(),
                order.getOrderedAt()
        );
    }
}
