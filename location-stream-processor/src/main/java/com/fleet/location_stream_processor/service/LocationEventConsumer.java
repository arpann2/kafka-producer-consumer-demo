package com.fleet.location_stream_processor.service;

import com.fleet.location_stream_processor.config.ApplicationConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LocationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(LocationEventConsumer.class);

    @KafkaListener(topics = ApplicationConstants.DRIVER_LOCATION_EVENTS, groupId = ApplicationConstants.GROUP_ID)
    public void consumeLocationEvent(String payload) {
        log.info("Received location event: {}", payload);
    }
}