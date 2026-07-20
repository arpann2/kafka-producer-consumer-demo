package com.fleet.driver_telemetry_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic driverLocationEventsTopic() {
        return TopicBuilder.name(ApplicationConstants.DRIVER_LOCATION_EVENTS)
                .partitions(1)
                .replicas(1)
                .build();
    }

}