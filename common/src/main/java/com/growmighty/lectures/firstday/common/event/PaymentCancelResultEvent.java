package com.growmighty.lectures.firstday.common.event;

/**
 * 결제 서비스가 처리 결과를 알리는 이벤트.
 *
 * <p>success = true  → 결제 취소 성공  → 주문 서비스는 주문을 CANCELED 로 확정
 * <p>success = false → 결제 취소 실패  → 주문 서비스는 보상(compensation)으로 주문을 원상복구
 */
public record PaymentCancelResultEvent(
        Long orderId,
        boolean success,
        String reason
) {

    public static PaymentCancelResultEvent success(Long orderId) {
        return new PaymentCancelResultEvent(orderId, true, null);
    }

    public static PaymentCancelResultEvent failure(Long orderId, String reason) {
        return new PaymentCancelResultEvent(orderId, false, reason);
    }
}
