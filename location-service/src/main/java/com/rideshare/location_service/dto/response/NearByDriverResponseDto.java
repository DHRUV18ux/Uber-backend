package com.rideshare.location_service.dto.response;

import lombok.*;


@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class NearByDriverResponseDto {
     private String driverId;
     private Double latitude;
     private Double longitude;
     private Double distanceInkm;
}
