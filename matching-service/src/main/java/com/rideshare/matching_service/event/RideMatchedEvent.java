package com.rideshare.matching_service.event;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideMatchedEvent {
    private String rideId;
    private String riderId;
    private String driverId;
    private Double driverLatitude;
    private Double driverLongitude;
    private Double distanceToPickupKm;
}
