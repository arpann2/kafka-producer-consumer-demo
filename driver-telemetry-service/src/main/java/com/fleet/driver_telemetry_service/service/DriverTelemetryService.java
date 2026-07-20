package com.fleet.driver_telemetry_service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fleet.driver_telemetry_service.config.ApplicationConstants;
import com.fleet.driver_telemetry_service.model.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class DriverTelemetryService {

    private static final Logger log = LoggerFactory.getLogger(DriverTelemetryService.class);
    private static final double COORDINATE_STEP = 0.001;

    private final AtomicInteger stepCount = new AtomicInteger(0);
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DriverTelemetryService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishLocation() throws JsonProcessingException {
        int step = stepCount.getAndIncrement();
        Location location = new Location(
                ApplicationConstants.START_LATITUDE + step * COORDINATE_STEP,
                ApplicationConstants.START_LONGITUDE + step * COORDINATE_STEP
        );
        String payload = objectMapper.writeValueAsString(location);
        kafkaTemplate.send(ApplicationConstants.DRIVER_LOCATION_EVENTS, payload);
        log.info("Published location event to {}: {}", ApplicationConstants.DRIVER_LOCATION_EVENTS, payload);
    }
}