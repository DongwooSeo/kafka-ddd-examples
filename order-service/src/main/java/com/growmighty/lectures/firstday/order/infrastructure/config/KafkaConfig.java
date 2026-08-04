package com.growmighty.lectures.firstday.order.infrastructure.config;

import com.growmighty.lectures.firstday.common.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * 카프카 토픽 설정.
 *
 * <p>직렬화/역직렬화 설정은 application.yml 에 있다.
 * 여기서는 애플리케이션 기동 시 필요한 토픽을 선언적으로 생성한다.
 * (이미 존재하면 아무 일도 일어나지 않는다 — 멱등)
 */
@Configuration
public class KafkaConfig {

    /**
     * 결제 취소 커맨드 토픽.
     *
     * <p>partitions(3): 파티션 수 = 컨슈머 그룹 내 최대 병렬 처리 수.
     * 수업에서는 3개로 두고, 컨슈머를 여러 개 띄워 파티션이 분배되는 걸 관찰해보자.
     *
     * <p>replicas(1): 브로커가 1대인 로컬 환경이라 1.
     * 운영에서는 보통 3 이상으로 두어 브로커 장애에도 데이터를 잃지 않게 한다.
     */
    @Bean
    public NewTopic paymentCancelCommandTopic() {
        return TopicBuilder.name(KafkaTopics.PAYMENT_CANCEL_COMMAND)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic paymentCancelResultTopic() {
        return TopicBuilder.name(KafkaTopics.PAYMENT_CANCEL_RESULT)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
