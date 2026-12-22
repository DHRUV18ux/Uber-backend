package com.rideshare.ride_service.event;

import com.rideshare.ride_service.service.RideService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideMatchedConsumer {
    private final RideService rideService;

    @KafkaListener(topics = "ride.matched", groupId = "ride-service-group")
    public void consume(RideMatchedEvent event) {
        log.info("Received ride.matched for ride {} driver {}", event.getRideId(), event.getDriverId());
        rideService.updateRideWithDriver(event.getRideId(), event.getDriverId());
    }
}
