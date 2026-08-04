package com.growmighty.lectures.firstday.order.presentation.dto;

import com.growmighty.lectures.firstday.order.application.dto.OrderResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 주문 API 응답 바디 — 표현 계층의 언어.
 *
 * <p>응용 계층의 OrderResult 를 API 스펙에 맞게 번역한다.
 * status 를 enum 이 아닌 String 으로 두는 것에 주목:
 * 표현 계층 DTO 는 도메인 타입(OrderStatus)조차 노출하지 않는다.
 * → 도메인 enum 이름을 리팩터링해도 API 스펙 관리(하위호환)는 여기서 따로 결정할 수 있다.
 */
public record OrderResponse(
        Long orderId,
        String productName,
        BigDecimal amount,
        String status,
        LocalDateTime orderedAt
) {

    public static OrderResponse from(OrderResult result) {
        return new OrderResponse(
                result.orderId(),
                result.productName(),
                result.amount(),
                result.status().name(),
                result.orderedAt()
        );
    }
}
