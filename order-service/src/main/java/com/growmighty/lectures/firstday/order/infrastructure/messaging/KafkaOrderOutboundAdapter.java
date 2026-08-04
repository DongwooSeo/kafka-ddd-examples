package com.growmighty.lectures.firstday.order.infrastructure.messaging;

import com.growmighty.lectures.firstday.common.KafkaTopics;
import com.growmighty.lectures.firstday.common.event.PaymentCancelCommand;
import com.growmighty.lectures.firstday.order.application.port.out.OrderEventPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * 아웃바운드 어댑터: OrderEventPort 의 카프카 구현체.
 *
 * <p>응용 계층이 정의한 포트(인터페이스)를 인프라 계층이 구현한다.
 * 카프카를 RabbitMQ로 바꾸더라도 이 클래스만 교체하면 되고,
 * 응용/도메인 계층 코드는 단 한 줄도 바뀌지 않는다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaOrderOutboundAdapter implements OrderEventPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void publishPaymentCancelCommand(PaymentCancelCommand command) {
        String key = String.valueOf(command.orderId());

        // ★ 메시지 키를 orderId 로 지정하는 이유:
        //   카프카는 "같은 키 = 같은 파티션"을 보장하고, 파티션 안에서만 순서가 보장된다.
        //   → 같은 주문에 대한 메시지들은 항상 순서대로 처리된다.
        kafkaTemplate.send(KafkaTopics.PAYMENT_CANCEL_COMMAND, key, command)
                // send()는 비동기다! 발행 성공/실패는 콜백으로 확인한다.
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("[카프카 발행 성공] topic={}, partition={}, offset={}, orderId={}",
                                KafkaTopics.PAYMENT_CANCEL_COMMAND,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset(),
                                command.orderId());
                    } else {
                        // 실무에서는 여기서 재시도, DLQ, 혹은 Transactional Outbox 패턴을 고려한다.
                        log.error("[카프카 발행 실패] orderId={}", command.orderId(), ex);
                    }
                });
    }
}
