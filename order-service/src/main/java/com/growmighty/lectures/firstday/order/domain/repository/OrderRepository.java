package com.growmighty.lectures.firstday.order.domain.repository;

import com.growmighty.lectures.firstday.order.domain.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * 도메인 계층의 저장소 "인터페이스".
 *
 * <p>도메인은 "주문을 저장/조회할 수 있다"는 사실만 알면 되고,
 * 그것이 JPA인지 MongoDB인지는 인프라 계층의 구현 세부사항이다.
 * → 의존성 역전 원칙(DIP): 인프라가 도메인에 의존하게 만든다.
 */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(Long orderId);

    List<Order> findAll();
}
