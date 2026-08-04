package com.growmighty.lectures.firstday.order.domain.exception;

import com.growmighty.lectures.firstday.common.exception.BusinessException;
import com.growmighty.lectures.firstday.order.domain.model.OrderStatus;

/**
 * 애그리거트의 상태 전이 규칙 위반.
 * 예: 이미 취소된 주문을 다시 취소하려는 경우 → 409 Conflict 로 번역된다.
 */
public class InvalidOrderStatusException extends BusinessException {

    public InvalidOrderStatusException(String action, OrderStatus current) {
        super(OrderErrorCode.INVALID_ORDER_STATUS,
                action + "할 수 없는 주문 상태입니다: " + current);
    }
}
