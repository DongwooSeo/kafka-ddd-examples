package com.growmighty.lectures.firstday.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 기본 스캔 범위는 이 클래스의 패키지(...order) 하위뿐이라,
// 공통 모듈의 GlobalExceptionHandler(...common.api)까지 잡히도록 스캔 범위를 넓힌다.
@SpringBootApplication(scanBasePackages = "com.growmighty.lectures.firstday")
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
