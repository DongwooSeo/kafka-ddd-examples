package com.growmighty.lectures.firstday.payment.infrastructure.messaging;

import com.growmighty.lectures.firstday.common.KafkaTopics;
import com.growmighty.lectures.firstday.common.event.PaymentCancelCommand;
import com.growmighty.lectures.firstday.payment.application.port.in.CancelPaymentUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * 인바운드 어댑터: 주문 서비스가 발행한 결제 취소 커맨드를 수신한다.
 *
 * <p>주문 서비스의 컨트롤러(HTTP 진입점)와 같은 역할을 카프카로 하는 것뿐이다.
 * "받아서 유스케이스에 위임"이라는 구조는 동일하다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaPaymentInboundAdapter {

    private final CancelPaymentUseCase cancelPaymentUseCase;

    @KafkaListener(topics = KafkaTopics.PAYMENT_CANCEL_COMMAND)
    public void onPaymentCancelCommand(
            @Payload PaymentCancelCommand command,
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {

        log.info("[카프카 수신] topic={}, key={}, partition={}, command={}",
                KafkaTopics.PAYMENT_CANCEL_COMMAND, key, partition, command);

        cancelPaymentUseCase.cancelPayment(command);
    }
}
