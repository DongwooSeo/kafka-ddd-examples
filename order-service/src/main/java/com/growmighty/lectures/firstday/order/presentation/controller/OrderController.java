package com.growmighty.lectures.firstday.order.presentation.controller;

import com.growmighty.lectures.firstday.order.application.port.in.CancelOrderCommand;
import com.growmighty.lectures.firstday.order.application.port.in.CancelOrderUseCase;
import com.growmighty.lectures.firstday.order.application.port.in.CreateOrderUseCase;
import com.growmighty.lectures.firstday.order.application.service.OrderService;
import com.growmighty.lectures.firstday.common.api.ApiResponse;
import com.growmighty.lectures.firstday.order.presentation.dto.OrderCreateRequest;
import com.growmighty.lectures.firstday.order.presentation.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 표현 계층: HTTP 요청을 받아 유스케이스(인바운드 포트)로 위임한다.
 *
 * <p>컨트롤러가 하는 "번역" 작업 세 가지:
 * ① 요청 번역: OrderCreateRequest(웹) → CreateOrderCommand(응용)
 * ② 응답 번역: OrderResult(응용) → OrderResponse(웹)
 * ③ 포장: 모든 응답을 ApiResponse 공통 봉투에 담는다
 *
 * <p>컨트롤러는 구현체(OrderService)가 아닌 인터페이스(UseCase)에 의존한다.
 * → 표현 계층과 응용 계층이 포트로 분리되어 있다는 것이 핵심.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    //유즈케이스 활용 방안입니다. orderService를 통해 호출을 진행해도 되지만, 이후에 adapter in의 Web컨트롤러로 접근시 아래와 같이 UseCase를 통해 접근하시면 됩니다.
    private final CreateOrderUseCase createOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final OrderService orderService; // 단순 조회는 서비스 직접 사용 (수업 편의)

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody OrderCreateRequest request) {
        OrderResponse response = OrderResponse.from(
                createOrderUseCase.createOrder(request.toCommand()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response));
    }

    /**
     * 주문 취소 요청.
     *
     * <p>200 OK 가 아니라 202 Accepted 를 반환하는 이유:
     * 취소가 "완료"된 게 아니라 "접수"만 된 상태이기 때문이다.
     * 실제 확정은 결제 서비스의 카프카 응답이 도착한 뒤 비동기로 일어난다.
     * → 잠시 후 GET 으로 다시 조회하면 CANCELED(성공) 또는 ORDERED(보상됨)로 바뀌어 있다.
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable Long orderId) {
        OrderResponse response = OrderResponse.from(
                cancelOrderUseCase.cancelOrder(new CancelOrderCommand(orderId)));
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok(response));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(
                ApiResponse.ok(OrderResponse.from(orderService.getOrder(orderId))));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrders() {
        List<OrderResponse> responses = orderService.getOrders().stream()
                .map(OrderResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
