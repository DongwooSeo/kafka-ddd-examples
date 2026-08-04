# Kafka + DDD 예제 프로젝트 (주문 취소 사가)

수강생용 예제 프로젝트입니다. **DDD 계층형 아키텍처(포트/어댑터)** 위에서 **카프카**로
두 마이크로서비스가 협력하는 **사가(Saga) 오케스트레이션 패턴**을 학습합니다.

## 전체 그림

```
                (HTTP)                    (Kafka)                      (Kafka)
  사용자 ──▶ order-service ──▶ payment.cancel-command.v1 ──▶ payment-service
                  ▲                                                │
                  └────────── payment.cancel-result.v1 ◀───────────┘
```

**주문 취소 사가 흐름**

| 단계 | 성공 시나리오 | 실패 시나리오 (보상) |
|---|---|---|
| ① | `POST /api/orders/{id}/cancel` → 주문 상태 `ORDERED → CANCEL_REQUESTED` | 동일 |
| ② | 주문 서비스가 `payment.cancel-command.v1` 토픽에 커맨드 발행 | 동일 |
| ③ | 결제 서비스가 취소 처리 성공 | 결제 서비스가 취소 **실패** (금액 ≥ 100만 원 시뮬레이션) |
| ④ | `payment.cancel-result.v1` 에 성공 이벤트 발행 | 실패 이벤트 발행 |
| ⑤ | 주문 상태 `CANCEL_REQUESTED → CANCELED` 확정 | **보상 트랜잭션**: `CANCEL_REQUESTED → ORDERED` 복구 |

## 모듈 구성

```
kafka-ddd-examples/
├── common/            공유 모듈
│     ├ event/           카프카 메시지 계약 (토픽 이름, 이벤트 record — 순수 자바)
│     ├ exception/       BusinessException, ErrorCode (순수 자바)
│     └ api/             ApiResponse 공통 응답, GlobalExceptionHandler (spring-web)
├── order-service/     주문 서비스 (8080) — 사가 오케스트레이터
└── payment-service/   결제 서비스 (8081) — 사가 참여자
```

### order-service 패키지 구조 (DDD 계층형 + 포트/어댑터)

```
com.growmighty.lectures.firstday.order/
├── presentation/                          # 표현 계층: 외부 요청을 받는 곳
│   ├── controller/OrderController         #   → 인바운드 포트(UseCase)에만 의존
│   └── dto/                               #   표현 계층의 언어
│       ├── OrderCreateRequest             #     웹 요청 (+validation) → toCommand()
│       └── OrderResponse                  #     웹 응답 (도메인 타입 노출 없음)
├── application/                           # 응용 계층: 유스케이스, 흐름 제어
│   ├── port/in/                           #   인바운드 포트 + 입력 모델 (Command)
│   ├── port/out/OrderEventPort            #   아웃바운드 포트 ("메시지를 내보낸다"는 요구만 정의)
│   ├── service/OrderService               #   유스케이스 구현
│   ├── saga/OrderSagaOrchestrator         #   ⭐ 사가 흐름 지휘 (확정/보상 결정)
│   ├── dto/OrderResult                    #   응용 계층의 출력 모델
│   └── exception/OrderNotFoundException   #   유스케이스 전제조건 실패 (애그리거트는 못 던지는 예외)
├── domain/                                # 도메인 계층: 핵심 비즈니스 규칙
│   ├── model/Order, OrderStatus           #   상태 전이 규칙은 애그리거트 메서드 안에!
│   ├── repository/OrderRepository         #   인터페이스만! (DIP)
│   └── exception/                         #   주문 도메인의 예외 관리
│       ├── OrderErrorCode                 #     "ORDER-xxx" 에러 코드 카탈로그 (ErrorCode 구현)
│       └── InvalidOrderStatusException    #     애그리거트가 던지는 도메인 예외 → 409
└── infrastructure/                        # 인프라 계층: 외부 시스템과의 통신
    ├── messaging/KafkaOrderOutboundAdapter#   OrderEventPort 의 카프카 구현
    ├── messaging/KafkaOrderInboundAdapter #   @KafkaListener → 사가 오케스트레이터에 위임
    ├── persistence/OrderRepositoryImpl    #   도메인 리포지토리의 JPA 구현
    └── config/KafkaConfig                 #   토픽 선언
```

**의존성 방향**: `presentation → application ← infrastructure`, 그리고 모두가 `domain`을 향한다.
도메인/응용 계층에는 카프카 관련 import가 **하나도 없다**는 것을 직접 확인해보세요.

## 실행 방법

### 1. 카프카 기동 (Docker 필요)

```bash
docker compose up -d
```

- 카프카 브로커: `localhost:9092`
- 카프카 웹 UI: http://localhost:8989 (토픽·메시지·컨슈머 그룹을 눈으로 확인)

### 2. 두 서비스 실행 (터미널 2개)

```bash
./gradlew :order-service:bootRun
```

```bash
./gradlew :payment-service:bootRun
```

### 3. 실습 시나리오

`http/order-api.http` (IntelliJ HTTP Client) 파일을 열어 순서대로 실행하거나, curl 사용:

**성공 시나리오 — 취소 확정**

```bash
curl -X POST localhost:8080/api/orders -H 'Content-Type: application/json' -d '{"productName":"카프카 완벽 가이드","amount":35000}'
```

```bash
curl -X POST localhost:8080/api/orders/1/cancel
```

```bash
curl localhost:8080/api/orders/1
```

→ 취소 직후엔 `CANCEL_REQUESTED`, 잠시 후 조회하면 `CANCELED`.

**실패 시나리오 — 보상 트랜잭션** (100만 원 이상은 결제 취소 실패로 시뮬레이션)

```bash
curl -X POST localhost:8080/api/orders -H 'Content-Type: application/json' -d '{"productName":"맥북 프로 M4","amount":3200000}'
```

```bash
curl -X POST localhost:8080/api/orders/2/cancel
```

```bash
curl localhost:8080/api/orders/2
```

→ `CANCEL_REQUESTED` 였다가, 실패 이벤트 수신 후 **`ORDERED` 로 원상복구**된다.
양쪽 서비스의 로그에서 `[사가 시작]` → `[결제 취소 실패]` → `[사가 보상]` 순서를 확인하세요.

## 학습 포인트

1. **포트/어댑터**: 응용 계층은 `OrderEventPort` 인터페이스만 알고, 카프카는 인프라의
   `KafkaOrderOutboundAdapter`에 격리되어 있다. 카프카를 다른 기술로 바꿔도 도메인은 무변경.
2. **메시지 키 = orderId**: 같은 키는 같은 파티션으로 가므로 주문 단위 순서가 보장된다.
3. **커맨드 vs 이벤트**: `PaymentCancelCommand`(~해라) / `PaymentCancelResultEvent`(~가 일어났다).
4. **중간 상태의 필요성**: 비동기 처리 중임을 표현하는 `CANCEL_REQUESTED` 상태와 202 Accepted 응답.
5. **사가 보상 트랜잭션**: 분산 환경에서 DB 롤백 대신 "되돌리는 작업"으로 일관성을 맞춘다.
6. **컨슈머 그룹**: `order-service` / `payment-service` 그룹이 각자 독립적으로 소비한다.
7. **계층별 DTO**: `OrderCreateRequest/OrderResponse`(표현) ↔ `Command/OrderResult`(응용) ↔ `Order`(도메인).
   각 계층은 자기 언어로 말하고, 경계에서 번역한다. 도메인 타입은 API 밖으로 새지 않는다.
8. **API 공통 응답**: 모든 응답은 `{success, data, error}` 봉투로 통일. 예외 → HTTP 상태코드/에러코드
   번역은 공통 모듈의 `GlobalExceptionHandler` 한곳에서만 일어난다.
9. **BusinessException + 도메인별 ErrorCode**: 각 도메인은 `OrderErrorCode("ORDER-001", ...)` 처럼
   자기 에러 코드를 enum 으로 관리하고, 예외는 `BusinessException` 을 상속해 코드를 들고 다닌다.
   → 새 예외를 추가해도 공통 핸들러는 수정할 필요가 없다.
10. **도메인 예외 vs 응용 예외**: 구분 질문은 하나 — "애그리거트가 던질 수 있는 예외인가?"
    상태 전이 위반(`InvalidOrderStatusException`)은 애그리거트 내부에서 던져지므로 도메인 예외,
    조회 대상 없음(`OrderNotFoundException`)은 유스케이스의 전제조건 실패이므로 응용 계층 예외다.

## 더 해보기 (심화 과제)

- `payment-service`를 2개(포트만 바꿔서) 띄우고, 3개 파티션이 어떻게 분배되는지 카프카 UI에서 관찰
- 결제 서비스를 잠시 꺼둔 채 취소 요청 → 다시 켰을 때 밀린 메시지가 처리되는 것 확인 (내구성)
- 같은 결과 이벤트가 두 번 오면? → 사가 오케스트레이터에 멱등성(idempotency) 처리 추가해보기
- Transactional Outbox 패턴 조사: "DB 저장 + 카프카 발행"을 원자적으로 묶는 방법
