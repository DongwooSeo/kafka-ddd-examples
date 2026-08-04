package com.growmighty.lectures.firstday.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 공통 모듈(...common.api)의 GlobalExceptionHandler 까지 스캔 범위에 포함
@SpringBootApplication(scanBasePackages = "com.growmighty.lectures.firstday")
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
