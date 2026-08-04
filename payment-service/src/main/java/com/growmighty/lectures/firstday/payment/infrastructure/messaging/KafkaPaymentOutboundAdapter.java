package com.growmighty.lectures.firstday.payment.infrastructure.messaging;

import com.growmighty.lectures.firstday.common.KafkaTopics;
import com.growmighty.lectures.firstday.common.event.PaymentCancelResultEvent;
import com.growmighty.lectures.firstday.payment.application.port.out.PaymentEventPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * 아웃바운드 어댑터: 결제 취소 결과 이벤트를 카프카로 발행한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaPaymentOutboundAdapter implements PaymentEventPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void publishPaymentCancelResult(PaymentCancelResultEvent event) {
        // 커맨드를 받을 때 쓴 키(orderId)를 응답에도 그대로 사용 → 주문별 순서 보장 유지
        String key = String.valueOf(event.orderId());

        kafkaTemplate.send(KafkaTopics.PAYMENT_CANCEL_RESULT, key, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("[카프카 발행 성공] topic={}, orderId={}, success={}",
                                KafkaTopics.PAYMENT_CANCEL_RESULT, event.orderId(), event.success());
                    } else {
                        log.error("[카프카 발행 실패] orderId={}", event.orderId(), ex);
                    }
                });
    }
}
