package com.rideshare.location_service.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class RideDriverReleaseEvent {
    private String eventId;
    private Instant occurredAt;
    private String rideId;
    private String driverId;
}
