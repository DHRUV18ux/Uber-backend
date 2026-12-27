package com.rideshare.location_service.event;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideDriverReleaseEvent {
    private String rideId;
    private String driverId;
}
