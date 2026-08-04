package com.growmighty.lectures.firstday.order.application.port.in;

public record CancelOrderCommand(
        Long orderId
) {
}
