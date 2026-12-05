package com.kkansal.gatekeeper.smart_gateway_service.config;

import com.kkansal.gatekeeper.smart_gateway_service.producer.RequestEventPublisher;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic requestForwardedTopic(@Value("${analytics.topic.partitions:3}") int partitions) {
        return TopicBuilder.name(RequestEventPublisher.TOPIC)
                .partitions(partitions)
                .replicas(1)
                .build();
    }
}
