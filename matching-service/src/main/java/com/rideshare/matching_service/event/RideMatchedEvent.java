package com.rideshare.matching_service.event;

import lombok.*;

import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideMatchedEvent {
    private String eventId;
    private String rideId;
    private String riderId;
    private String driverId;
    private Double driverLatitude;
    private Double driverLongitude;
    private Double distanceToPickupKm;
    private Instant occurredAt;
}
