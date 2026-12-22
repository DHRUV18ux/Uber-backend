package com.rideshare.matching_service.event;


//Event consumed from the kafka topic ride.requested
//published  by Ride Service  when a rider requested a ride


import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideRequestedEvent {
    private String rideId;
    private String riderId;

    private Double pickupLatitude;
    private Double pickupLongitude;
    private String pickupAddress;

    private Double dropLatitude;
    private Double dropLongitude;
    private String dropAddress;
}
