package com.lamp.log.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String LOGS_RAW_TOPIC = "logs-raw";
    public static final String LOGS_PROCESSED_TOPIC = "logs-processed";

    @Bean
    public NewTopic logsRawTopic() {
        return TopicBuilder.name(LOGS_RAW_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic logsProcessedTopic() {
        return TopicBuilder.name(LOGS_PROCESSED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
