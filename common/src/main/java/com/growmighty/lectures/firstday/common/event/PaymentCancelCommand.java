package com.growmighty.lectures.firstday.common.event;

import java.math.BigDecimal;

/**
 * 주문 서비스가 결제 서비스에게 보내는 "결제 취소" 커맨드.
 *
 * <p>커맨드(Command)는 "~를 해라"라는 요청이고,
 * 이벤트(Event)는 "~가 일어났다"라는 사실 통지다.
 * 오케스트레이션 사가에서는 오케스트레이터(주문 서비스)가 참여자에게 커맨드를 보낸다.
 *
 * <p>record 를 쓰면 불변(immutable) 메시지가 되어
 * 직렬화/역직렬화에 안전하고 의도가 명확해진다.
 */
public record PaymentCancelCommand(
        Long orderId,
        BigDecimal amount
) {
}
