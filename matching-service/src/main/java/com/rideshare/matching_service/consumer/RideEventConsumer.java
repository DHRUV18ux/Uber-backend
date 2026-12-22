package com.rideshare.matching_service.consumer;

import com.rideshare.matching_service.event.RideRequestedEvent;
import com.rideshare.matching_service.service.MatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideEventConsumer {

    private final MatchingService matchingService;

    //RideEventConsumer will consume the ride.requested events from the kafka and
    // it will call the matching service
    // Triggered every time rideService published the new ride request
    // flow-> rideService->kafka(ride.requested)->rideEventConsumer->matching service
    @KafkaListener(
            topics = "ride.requested",
            groupId = "matching-service-group"
    )
    public void consume(RideRequestedEvent event) {
        try {
            log.info("Received ride.requested for ride {}", event.getRideId());
            matchingService.matchDriverForRide(event);
        } catch (Exception e) {
            log.error("Error processing ride request: {} - {}",
                    event.getRideId(), e.getMessage());

        }
    }
}
