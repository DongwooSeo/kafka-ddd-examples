package com.growmighty.lectures.firstday.common;

/**
 * 카프카 토픽 이름을 한곳에서 관리한다.
 *
 * <p>토픽 이름 규칙: {@code <도메인>.<이벤트/커맨드>.<버전>}
 * 버전을 붙여두면 나중에 메시지 스키마가 바뀌어도(v2) 기존 컨슈머를 깨뜨리지 않고
 * 점진적으로 이전할 수 있다.
 */
public final class KafkaTopics {

    /** 주문 서비스 → 결제 서비스 : "결제를 취소하라"는 커맨드 */
    public static final String PAYMENT_CANCEL_COMMAND = "payment.cancel-command.v1";

    /** 결제 서비스 → 주문 서비스 : 결제 취소 처리 결과 이벤트 */
    public static final String PAYMENT_CANCEL_RESULT = "payment.cancel-result.v1";

    private KafkaTopics() {
    }
}
