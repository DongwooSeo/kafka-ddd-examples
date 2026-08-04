package com.growmighty.lectures.firstday.payment.application.service;

import com.growmighty.lectures.firstday.common.event.PaymentCancelCommand;
import com.growmighty.lectures.firstday.common.event.PaymentCancelResultEvent;
import com.growmighty.lectures.firstday.payment.application.port.in.CancelPaymentUseCase;
import com.growmighty.lectures.firstday.payment.application.port.out.PaymentEventPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 결제 취소 유스케이스 구현.
 *
 * <p>수업용 시뮬레이션 규칙:
 * 결제 금액이 100만 원 이상이면 "PG사 정책상 취소 불가"로 실패 처리한다.
 * → 실패 이벤트를 발행해서 주문 서비스의 "보상 트랜잭션"을 관찰할 수 있게 한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService implements CancelPaymentUseCase {

    /** 이 금액 이상이면 취소 실패를 시뮬레이션한다 */
    private static final BigDecimal CANCEL_LIMIT = new BigDecimal("1000000");

    private final PaymentEventPort paymentEventPort;

    @Override
    public void cancelPayment(PaymentCancelCommand command) {
        log.info("[결제 취소 시도] orderId={}, amount={}", command.orderId(), command.amount());

        PaymentCancelResultEvent result;
        if (command.amount().compareTo(CANCEL_LIMIT) >= 0) {
            // 실패 시나리오: 실제라면 PG사 API 호출이 실패한 상황
            result = PaymentCancelResultEvent.failure(
                    command.orderId(), "100만 원 이상 결제는 PG사 정책상 자동 취소 불가");
            log.warn("[결제 취소 실패] orderId={}, reason={}", command.orderId(), result.reason());
        } else {
            // 성공 시나리오: 실제라면 여기서 PG사 취소 API를 호출한다
            result = PaymentCancelResultEvent.success(command.orderId());
            log.info("[결제 취소 성공] orderId={}", command.orderId());
        }

        // 처리 결과를 이벤트로 발행 → 주문 서비스가 구독해서 사가를 마무리한다
        paymentEventPort.publishPaymentCancelResult(result);
    }
}
