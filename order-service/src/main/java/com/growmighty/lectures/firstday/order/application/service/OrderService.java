package com.growmighty.lectures.firstday.order.application.service;

import com.growmighty.lectures.firstday.order.application.dto.OrderResult;
import com.growmighty.lectures.firstday.order.application.port.in.CancelOrderCommand;
import com.growmighty.lectures.firstday.order.application.port.in.CancelOrderUseCase;
import com.growmighty.lectures.firstday.order.application.port.in.CreateOrderCommand;
import com.growmighty.lectures.firstday.order.application.port.in.CreateOrderUseCase;
import com.growmighty.lectures.firstday.order.application.saga.OrderSagaOrchestrator;
import com.growmighty.lectures.firstday.order.application.exception.OrderNotFoundException;
import com.growmighty.lectures.firstday.order.domain.model.Order;
import com.growmighty.lectures.firstday.order.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 유스케이스 구현체 (응용 서비스).
 *
 * <p>흐름 제어만 담당한다:
 * ① 애그리거트를 꺼내고 → ② 도메인 메서드를 호출하고 → ③ 사가를 시작한다.
 * 비즈니스 규칙("어떤 상태에서 취소 가능한가")은 Order 애그리거트 안에 있다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService implements CreateOrderUseCase, CancelOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderSagaOrchestrator sagaOrchestrator;

    @Override
    public OrderResult createOrder(CreateOrderCommand command) {
        Order order = Order.place(command.productName(), command.amount());
        orderRepository.save(order);

        log.info("[주문 생성] orderId={}, product={}, amount={}",
                order.getId(), order.getProductName(), order.getAmount());
        return OrderResult.from(order);
    }

    @Override
    public OrderResult cancelOrder(CancelOrderCommand command) {
        Order order = orderRepository.findById(command.orderId())
                .orElseThrow(() -> new OrderNotFoundException(command.orderId()));

        // ① 도메인 규칙 검증 + 상태 전이 (ORDERED → CANCEL_REQUESTED)
        order.requestCancel();

        // ② 취소 사가 시작 — 결제 서비스에 취소 커맨드를 발행
        //    최종 확정(CANCELED) 또는 롤백(ORDERED)은 카프카 응답이 오면 오케스트레이터가 처리
        sagaOrchestrator.startCancelSaga(order);

        return OrderResult.from(order);
    }

    @Transactional(readOnly = true)
    public OrderResult getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return OrderResult.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResult> getOrders() {
        return orderRepository.findAll().stream()
                .map(OrderResult::from)
                .toList();
    }
}
