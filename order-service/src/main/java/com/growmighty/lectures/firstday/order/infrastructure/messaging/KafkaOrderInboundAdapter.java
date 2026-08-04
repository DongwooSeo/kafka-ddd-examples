package com.growmighty.lectures.firstday.order.infrastructure.messaging;

import com.growmighty.lectures.firstday.common.KafkaTopics;
import com.growmighty.lectures.firstday.common.event.PaymentCancelResultEvent;
import com.growmighty.lectures.firstday.order.application.saga.OrderSagaOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * 인바운드 어댑터: 결제 서비스가 발행한 결과 이벤트를 수신한다.
 *
 * <p>어댑터는 "받아서 위임"만 한다. 비즈니스 판단(확정이냐 보상이냐)은
 * 응용 계층의 사가 오케스트레이터가 담당한다.
 * → @KafkaListener 가 붙은 클래스에 비즈니스 로직을 쓰기 시작하면
 *   테스트가 어려워지고 계층이 무너진다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaOrderInboundAdapter {

    private final OrderSagaOrchestrator sagaOrchestrator;

    /**
     * groupId 는 application.yml 의 spring.kafka.consumer.group-id 를 따른다.
     * 같은 그룹의 컨슈머들끼리 파티션을 나눠 갖는다(= 그룹 내에서는 한 메시지를 한 명만 처리).
     */
    @KafkaListener(topics = KafkaTopics.PAYMENT_CANCEL_RESULT)
    public void onPaymentCancelResult(
            @Payload PaymentCancelResultEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("[카프카 수신] topic={}, partition={}, offset={}, event={}",
                KafkaTopics.PAYMENT_CANCEL_RESULT, partition, offset, event);

        sagaOrchestrator.handlePaymentCancelResult(event);
    }
}
