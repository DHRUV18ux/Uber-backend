package com.rideshare.location_service.dto.request;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class DriverLocationRequestDto {
    private String driverId;
    private Double latitude;
    private Double longitude;
}
