package com.growmighty.lectures.firstday.order;

import com.growmighty.lectures.firstday.common.KafkaTopics;
import com.growmighty.lectures.firstday.common.event.PaymentCancelResultEvent;
import com.growmighty.lectures.firstday.order.application.dto.OrderResult;
import com.growmighty.lectures.firstday.order.application.port.in.CancelOrderCommand;
import com.growmighty.lectures.firstday.order.application.port.in.CancelOrderUseCase;
import com.growmighty.lectures.firstday.order.application.port.in.CreateOrderCommand;
import com.growmighty.lectures.firstday.order.application.port.in.CreateOrderUseCase;
import com.growmighty.lectures.firstday.order.application.service.OrderService;
import com.growmighty.lectures.firstday.order.domain.model.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * 주문 취소 사가 통합 테스트.
 *
 * <p>{@link EmbeddedKafka} 가 테스트용 인메모리 카프카 브로커를 띄워준다.
 * 도커 없이도 "발행 → 구독 → 상태 변경"의 전체 흐름을 검증할 수 있다.
 *
 * <p>결제 서비스는 이 테스트에 없으므로, 결제 서비스가 보낼 결과 이벤트를
 * 테스트 코드가 직접 발행해서 대신한다(= 협력 서비스 흉내내기).
 */
@SpringBootTest(properties = {
        // EmbeddedKafka 가 띄운 브로커 주소를 스프링 카프카 설정에 주입
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"
})
@EmbeddedKafka(partitions = 3, topics = {
        KafkaTopics.PAYMENT_CANCEL_COMMAND,
        KafkaTopics.PAYMENT_CANCEL_RESULT
})
class OrderCancelSagaIntegrationTest {

    @Autowired
    CreateOrderUseCase createOrderUseCase;

    @Autowired
    CancelOrderUseCase cancelOrderUseCase;

    @Autowired
    OrderService orderService;

    @Autowired
    KafkaTemplate<String, Object> kafkaTemplate;

    @Test
    @DisplayName("결제 취소 성공 이벤트를 받으면 주문이 CANCELED 로 확정된다")
    void cancelSaga_success() {
        // given: 주문 생성 후 취소 요청 (사가 시작)
        OrderResult order = createOrderUseCase.createOrder(
                new CreateOrderCommand("카프카 구현 가이드", new BigDecimal("35000")));
        OrderResult canceling = cancelOrderUseCase.cancelOrder(new CancelOrderCommand(order.orderId()));
        assertThat(canceling.status()).isEqualTo(OrderStatus.CANCEL_REQUESTED);

        // when: 결제 서비스인 척 성공 이벤트 발행
        kafkaTemplate.send(KafkaTopics.PAYMENT_CANCEL_RESULT,
                String.valueOf(order.orderId()),
                PaymentCancelResultEvent.success(order.orderId()));

        // then: 리스너가 이벤트를 소비하면 주문이 CANCELED 로 바뀐다 (비동기이므로 대기하며 검증)
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(orderService.getOrder(order.orderId()).status())
                        .isEqualTo(OrderStatus.CANCELED));
    }

    @Test
    @DisplayName("결제 취소 실패 이벤트를 받으면 보상 트랜잭션으로 주문이 ORDERED 로 복구된다")
    void cancelSaga_compensation() {
        // given
        OrderResult order = createOrderUseCase.createOrder(
                new CreateOrderCommand("맥북 프로 M4", new BigDecimal("3200000")));
        cancelOrderUseCase.cancelOrder(new CancelOrderCommand(order.orderId()));

        // when: 결제 서비스인 척 실패 이벤트 발행
        kafkaTemplate.send(KafkaTopics.PAYMENT_CANCEL_RESULT,
                String.valueOf(order.orderId()),
                PaymentCancelResultEvent.failure(order.orderId(), "PG사 취소 불가"));

        // then: 보상 트랜잭션이 실행되어 원래 상태로 돌아온다
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(orderService.getOrder(order.orderId()).status())
                        .isEqualTo(OrderStatus.ORDERED));
    }
}
