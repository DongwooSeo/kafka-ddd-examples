package com.growmighty.lectures.firstday.order.application.saga;

import com.growmighty.lectures.firstday.common.event.PaymentCancelCommand;
import com.growmighty.lectures.firstday.common.event.PaymentCancelResultEvent;
import com.growmighty.lectures.firstday.order.application.port.out.OrderEventPort;
import com.growmighty.lectures.firstday.order.application.exception.OrderNotFoundException;
import com.growmighty.lectures.firstday.order.domain.model.Order;
import com.growmighty.lectures.firstday.order.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * ⭐ 주문 취소 사가 오케스트레이터 (Orchestration 방식).
 *
 * <p>분산 시스템에서는 "주문 취소 + 결제 취소"를 하나의 DB 트랜잭션으로 묶을 수 없다.
 * (서비스가 다르고, DB가 다르니까!) 그래서 사가 패턴을 쓴다:
 *
 * <pre>
 *  [성공 시나리오]
 *  ① 주문: CANCEL_REQUESTED 로 변경 후 결제취소 커맨드 발행
 *  ② 결제: 취소 처리 → 성공 이벤트 발행
 *  ③ 주문: CANCELED 확정
 *
 *  [실패 시나리오 — 보상 트랜잭션]
 *  ① 주문: CANCEL_REQUESTED 로 변경 후 결제취소 커맨드 발행
 *  ② 결제: 취소 실패 → 실패 이벤트 발행
 *  ③ 주문: ORDERED 로 원상복구 (보상, compensation)
 * </pre>
 *
 * <p>오케스트레이션 방식은 이 클래스처럼 "지휘자"가 흐름을 한곳에서 관리한다.
 * (반대 개념인 Choreography 방식은 각 서비스가 서로의 이벤트를 구독하며 알아서 반응한다)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSagaOrchestrator {

    private final OrderRepository orderRepository;
    private final OrderEventPort orderEventPort;

    /**
     * 사가 시작: 결제 서비스에 결제 취소 커맨드를 발행한다.
     * (호출 전에 주문은 이미 CANCEL_REQUESTED 상태여야 한다)
     */
    public void startCancelSaga(Order order) {
        PaymentCancelCommand command = new PaymentCancelCommand(order.getId(), order.getAmount());
        orderEventPort.publishPaymentCancelCommand(command);

        log.info("[사가 시작] 결제 취소 커맨드 발행. orderId={}", order.getId());
    }

    /**
     * 사가 다음 단계: 결제 서비스의 처리 결과를 받아 확정하거나 보상한다.
     * (카프카 인바운드 어댑터가 이 메서드를 호출한다)
     */
    @Transactional
    public void handlePaymentCancelResult(PaymentCancelResultEvent event) {
        Order order = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new OrderNotFoundException(event.orderId()));

        if (event.success()) {
            order.completeCancel();
            log.info("[사가 완료] 결제 취소 성공 → 주문 취소 확정. orderId={}", order.getId());
        } else {
            // ★ 보상 트랜잭션: 이미 변경했던 상태를 "되돌리는" 작업
            order.revertCancel();
            log.warn("[사가 보상] 결제 취소 실패({}) → 주문을 ORDERED 로 복구. orderId={}",
                    event.reason(), order.getId());
        }
    }
}
