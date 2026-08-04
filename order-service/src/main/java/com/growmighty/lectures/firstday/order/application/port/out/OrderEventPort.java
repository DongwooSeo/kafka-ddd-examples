package com.growmighty.lectures.firstday.order.application.port.out;

import com.growmighty.lectures.firstday.common.event.PaymentCancelCommand;

/**
 * 아웃바운드 포트: "결제 취소를 요청한다"는 응용 계층의 요구사항.
 *
 * <p>응용 계층은 "메시지를 내보낸다"는 사실만 알고,
 * 그것이 카프카인지 RabbitMQ인지 HTTP인지 모른다.
 * 실제 카프카 발행은 infrastructure/messaging/KafkaOrderOutboundAdapter 가 담당한다.
 *
 * <p>→ 덕분에 응용 계층 테스트에서는 이 포트를 Mock으로 바꿔치기하면
 * 카프카 없이도 유스케이스를 검증할 수 있다.
 */
public interface OrderEventPort {

    void publishPaymentCancelCommand(PaymentCancelCommand command);
}
