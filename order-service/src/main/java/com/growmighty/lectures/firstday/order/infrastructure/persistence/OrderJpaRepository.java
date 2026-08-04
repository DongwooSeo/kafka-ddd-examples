package com.growmighty.lectures.firstday.order.infrastructure.persistence;

import com.growmighty.lectures.firstday.order.domain.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA 리포지토리 — 인프라 계층의 구현 세부사항.
 * 도메인 계층에는 노출되지 않는다.
 */
public interface OrderJpaRepository extends JpaRepository<Order, Long> {
}
