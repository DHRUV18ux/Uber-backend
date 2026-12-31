package com.rideshare.matching_service.event;

import lombok.*;

import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideNoDriverEvent {
    private String eventId;
    private Instant occurredAt;
    private String rideId;
    private String riderId;
    private String reason;
}
