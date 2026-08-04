package com.growmighty.lectures.firstday.payment.application.port.in;

import com.growmighty.lectures.firstday.common.event.PaymentCancelCommand;

/**
 * 인바운드 포트: "결제를 취소한다"는 유스케이스.
 *
 * <p>주문 서비스와 대칭 구조라는 점에 주목:
 * 트리거가 HTTP(컨트롤러)든 카프카(리스너)든, 진입점 어댑터는
 * 인바운드 포트를 통해 유스케이스를 호출한다.
 */
public interface CancelPaymentUseCase {

    void cancelPayment(PaymentCancelCommand command);
}
