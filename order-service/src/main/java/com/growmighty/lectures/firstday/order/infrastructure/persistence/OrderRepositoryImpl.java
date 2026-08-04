package com.growmighty.lectures.firstday.order.infrastructure.persistence;

import com.growmighty.lectures.firstday.order.domain.model.Order;
import com.growmighty.lectures.firstday.order.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 도메인 리포지토리 인터페이스의 JPA 구현체 (어댑터).
 *
 * <p>도메인 인터페이스(OrderRepository)와 Spring Data JPA(OrderJpaRepository)를
 * 이어주는 얇은 어댑터. 이 간접 계층 덕분에 도메인이 Spring Data 에 직접 의존하지 않는다.
 */
@Repository
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository jpaRepository;

    @Override
    public Order save(Order order) {
        return jpaRepository.save(order);
    }

    @Override
    public Optional<Order> findById(Long orderId) {
        return jpaRepository.findById(orderId);
    }

    @Override
    public List<Order> findAll() {
        return jpaRepository.findAll();
    }
}
