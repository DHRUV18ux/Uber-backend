package com.rideshare.ride_service.event;

import com.rideshare.ride_service.service.RideService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideMatchedConsumer {
    private final RideService rideService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "ride.matched", groupId = "ride-service-group")
    public void consume(String payload) {
        RideMatchedEvent event=objectMapper.readValue(payload,RideMatchedEvent.class);
        log.info("Received ride.matched for ride {} driver {}", event.getRideId(), event.getDriverId());
        rideService.updateRideWithDriver(event.getRideId(), event.getDriverId());
    }
    @KafkaListener(topics = "ride.no_driver", groupId = "ride-service-group")
    public void consumeNoDriver(String payload) {
        RideNoDriverEvent event = objectMapper.readValue(payload, RideNoDriverEvent.class);
        log.warn("Received ride.no_driver for ride {}", event.getRideId());
        rideService.markNoDriverFound(event);
    }
}
