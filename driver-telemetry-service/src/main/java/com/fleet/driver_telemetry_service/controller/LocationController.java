package com.fleet.driver_telemetry_service.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fleet.driver_telemetry_service.service.DriverTelemetryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/locations")
public class LocationController {

    private final DriverTelemetryService driverTelemetryService;

    public LocationController(DriverTelemetryService driverTelemetryService) {
        this.driverTelemetryService = driverTelemetryService;
    }

    @PostMapping("/publish")
    public ResponseEntity<String> publishLocation() throws JsonProcessingException {
        driverTelemetryService.publishLocation();
        return ResponseEntity.ok("Location event published to Kafka");
    }
}