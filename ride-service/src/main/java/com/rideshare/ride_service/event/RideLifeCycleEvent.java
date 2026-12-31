package com.rideshare.ride_service.event;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideLifeCycleEvent {
    private String eventId;
    private String rideId;
    private String riderId;
    private String driverId;
    private BigDecimal fare;
    private Instant occurredAt;
}
