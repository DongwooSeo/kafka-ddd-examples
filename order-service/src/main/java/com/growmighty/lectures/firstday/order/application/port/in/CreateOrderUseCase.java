package com.growmighty.lectures.firstday.order.application.port.in;

import com.growmighty.lectures.firstday.order.application.dto.OrderResult;

/**
 * 인바운드 포트: "주문을 생성한다"는 유스케이스.
 *
 * <p>컨트롤러(표현 계층)는 이 인터페이스에만 의존한다.
 * 구현체가 OrderService인지, 테스트용 Fake인지 컨트롤러는 모른다.
 *
 * <p>입력은 Command, 출력은 Result — 둘 다 응용 계층의 언어다.
 * 웹의 Request/Response 로 번역하는 일은 표현 계층에서 한다.
 */
public interface CreateOrderUseCase {

    OrderResult createOrder(CreateOrderCommand command);
}
