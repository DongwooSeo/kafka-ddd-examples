package com.growmighty.lectures.firstday.order.presentation.dto;

import com.growmighty.lectures.firstday.order.application.port.in.CreateOrderCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * 주문 생성 API 요청 바디 — 표현 계층의 언어.
 *
 * <p>validation 어노테이션(@NotBlank 등)은 "웹 요청 형식 검증"이므로 표현 계층 소관.
 * 유스케이스에 넘길 때는 {@link #toCommand()} 로 응용 계층의 언어(Command)로 번역한다.
 * → 응용 계층은 JSON 필드명이 바뀌든 validation 규칙이 바뀌든 영향받지 않는다.
 */
public record OrderCreateRequest(
        @NotBlank(message = "상품명은 필수입니다")
        String productName,

        @NotNull(message = "주문 금액은 필수입니다")
        @Positive(message = "주문 금액은 0보다 커야 합니다")
        BigDecimal amount
) {

    public CreateOrderCommand toCommand() {
        return new CreateOrderCommand(productName, amount);
    }
}
