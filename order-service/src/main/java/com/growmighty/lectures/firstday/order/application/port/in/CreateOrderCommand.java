package com.growmighty.lectures.firstday.order.application.port.in;

import java.math.BigDecimal;

/**
 * 유스케이스 입력 모델.
 *
 * <p>웹 요청 DTO(OrderRequest)를 그대로 유스케이스에 넘기지 않고
 * 커맨드 객체로 변환하는 이유: 응용 계층이 웹 계층의 형식(JSON, validation 어노테이션 등)에
 * 끌려다니지 않게 하기 위해서다.
 */
public record CreateOrderCommand(
        String productName,
        BigDecimal amount
) {
}
