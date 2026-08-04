package com.growmighty.lectures.firstday.order.domain.model;

import com.growmighty.lectures.firstday.order.domain.exception.InvalidOrderStatusException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 주문 애그리거트 루트.
 *
 * <p>상태 전이 규칙(비즈니스 규칙)은 반드시 애그리거트 안의 메서드로만 일어난다.
 * 서비스 계층에서 {@code order.setStatus(...)} 를 남발하면
 * "취소 요청 중이 아닌 주문이 갑자기 CANCELED가 되는" 버그를 컴파일러가 막아줄 수 없다.
 */
@Entity
@Table(name = "orders") // ORDER 는 SQL 예약어라 테이블명을 orders 로
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 스펙용 기본 생성자 — 외부에서 못 쓰게 protected
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING) // ORDINAL 은 enum 순서가 바뀌면 데이터가 깨진다. 항상 STRING!
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private LocalDateTime orderedAt;

    private Order(String productName, BigDecimal amount) {
        this.productName = productName;
        this.amount = amount;
        this.status = OrderStatus.ORDERED;
        this.orderedAt = LocalDateTime.now();
    }

    /** 생성 의도를 드러내는 정적 팩토리 — new 보다 의미가 명확하다 */
    public static Order place(String productName, BigDecimal amount) {
        return new Order(productName, amount);
    }

    /** 취소 요청: ORDERED 상태에서만 가능 (사가 시작) */
    public void requestCancel() {
        if (this.status != OrderStatus.ORDERED) {
            throw new InvalidOrderStatusException("취소", this.status);
        }
        this.status = OrderStatus.CANCEL_REQUESTED;
    }

    /** 취소 확정: 결제 취소 성공 이벤트를 받았을 때 (사가 완료) */
    public void completeCancel() {
        if (this.status != OrderStatus.CANCEL_REQUESTED) {
            throw new InvalidOrderStatusException("취소 확정", this.status);
        }
        this.status = OrderStatus.CANCELED;
    }

    /** 보상 트랜잭션: 결제 취소 실패 → 주문을 원래 상태로 되돌린다 (사가 롤백) */
    public void revertCancel() {
        if (this.status != OrderStatus.CANCEL_REQUESTED) {
            throw new InvalidOrderStatusException("취소 복구", this.status);
        }
        this.status = OrderStatus.ORDERED;
    }
}
