package com.rideshare.location_service.dto.response;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class ReservationResponseDto {

    private String driverId;
    private Double latitude;
    private Double longitude;
}
