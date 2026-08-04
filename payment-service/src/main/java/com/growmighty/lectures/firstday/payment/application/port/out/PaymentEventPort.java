package com.growmighty.lectures.firstday.payment.application.port.out;

import com.growmighty.lectures.firstday.common.event.PaymentCancelResultEvent;

/**
 * 아웃바운드 포트: 결제 취소 처리 결과를 외부에 알린다.
 * 구현체는 infrastructure/messaging/KafkaPaymentOutboundAdapter.
 */
public interface PaymentEventPort {

    void publishPaymentCancelResult(PaymentCancelResultEvent event);
}
