package com.growmighty.lectures.firstday.order.application.port.in;

import com.growmighty.lectures.firstday.order.application.dto.OrderResult;

/**
 * 인바운드 포트: "주문을 취소한다"는 유스케이스.
 *
 * <p>주의: 이 유스케이스는 취소를 "확정"하지 않는다.
 * 취소 사가를 "시작"할 뿐이고, 최종 확정/롤백은 결제 서비스의 응답(카프카 이벤트)이
 * 도착한 뒤 사가 오케스트레이터가 결정한다. → 그래서 API 응답도 202 Accepted.
 */
public interface CancelOrderUseCase {

    OrderResult cancelOrder(CancelOrderCommand command);
}
