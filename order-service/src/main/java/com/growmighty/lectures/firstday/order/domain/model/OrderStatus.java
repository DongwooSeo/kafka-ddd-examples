package com.growmighty.lectures.firstday.order.domain.model;

/**
 * 주문 상태.
 *
 * <p>사가(Saga)에서는 "취소 요청됨" 같은 중간 상태(pending state)가 반드시 필요하다.
 * 결제 취소가 비동기(카프카)로 처리되는 동안 주문이 어떤 상태인지 표현해야 하기 때문이다.
 */
public enum OrderStatus {

    /** 주문 완료 (결제 완료 상태라고 가정) */
    ORDERED,

    /** 취소 요청됨 — 결제 서비스의 응답을 기다리는 중간 상태 */
    CANCEL_REQUESTED,

    /** 취소 확정 — 결제 취소까지 성공적으로 끝남 */
    CANCELED
}
