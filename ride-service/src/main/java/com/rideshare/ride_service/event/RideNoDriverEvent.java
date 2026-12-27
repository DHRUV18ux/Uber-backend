package com.rideshare.ride_service.event;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideNoDriverEvent {
    private String rideId;
    private String riderId;
    private String reason;
}
