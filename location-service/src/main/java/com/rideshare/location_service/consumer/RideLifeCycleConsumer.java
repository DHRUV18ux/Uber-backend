package com.rideshare.location_service.consumer;

import com.rideshare.location_service.event.RideDriverReleaseEvent;
import com.rideshare.location_service.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideLifeCycleConsumer {
    private final LocationService locationService;
    private final ObjectMapper objectMapper;


    @KafkaListener(topics = {"ride.completed","ride.cancelled","ride.driver_release"}
            , groupId = "location-service-group")
    public void consumerRideCompleted(String payload) {
        RideDriverReleaseEvent event = objectMapper.readValue(payload, RideDriverReleaseEvent.class);
        if (event.getRideId() != null && !event.getRideId().isBlank()) {
            locationService.releaseDriver(event.getRideId());
        }
    }

}
