package com.rideshare.ride_service.event;

import lombok.*;

import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideNoDriverEvent {
    private String eventId;
    private String rideId;
    private String riderId;
    private String reason;
    private Instant occurredAt;
}
