package com.rideshare.matching_service.dto;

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
