package com.lamp.alert.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String ALERT_EVENTS_TOPIC = "alert-events";

    @Bean
    public NewTopic alertEventsTopic() {
        return TopicBuilder.name(ALERT_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
