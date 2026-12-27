package com.rideshare.location_service.consumer;

import com.rideshare.location_service.event.RideDriverReleaseEvent;
import com.rideshare.location_service.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideLifeCycleConsumer {
    private final LocationService locationService;

    @KafkaListener(topics = "ride.completed", groupId = "location-service-group")
    public void consumerRideCompleted(RideDriverReleaseEvent event){
        if(event.getDriverId()==null || event.getDriverId().isBlank()){
            return;
        }
        log.info("Ride {} completed. Releasing driver {}", event.getRideId(), event.getDriverId());
        locationService.releaseDriver(event.getDriverId());
    }

    @KafkaListener(topics = "ride.cancelled", groupId = "location-service-group")
    public void consumeRideCancelled(RideDriverReleaseEvent event) {
        if (event.getDriverId() == null || event.getDriverId().isBlank()) {
            log.debug("Ride {} cancelled before driver assignment. Nothing to release.", event.getRideId());
            return;
        }
        log.info("Ride {} cancelled. Releasing driver {}", event.getRideId(), event.getDriverId());
        locationService.releaseDriver(event.getDriverId());
    }
}
