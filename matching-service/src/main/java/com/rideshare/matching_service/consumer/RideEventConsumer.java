package com.rideshare.matching_service.consumer;

import com.rideshare.matching_service.event.RideRequestedEvent;
import com.rideshare.matching_service.service.MatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideEventConsumer {

    private final MatchingService matchingService;
    private final ObjectMapper objectMapper;

    //RideEventConsumer will consume the ride.requested events from the kafka and
    // it will call the matching service
    // Triggered every time rideService published the new ride request
    // flow-> rideService->kafka(ride.requested)->rideEventConsumer->matching service
    @KafkaListener(
            topics = "ride.requested",
            groupId = "matching-service-group"
    )
    public void consume(String payload) {
        RideRequestedEvent event = objectMapper.readValue(payload, RideRequestedEvent.class);
        log.info("Received ride.requested for ride {}", event.getRideId());
        matchingService.matchDriverForRide(event);
    }
}
