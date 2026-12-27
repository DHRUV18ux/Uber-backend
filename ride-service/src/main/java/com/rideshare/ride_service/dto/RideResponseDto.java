package com.rideshare.ride_service.dto;

import com.rideshare.ride_service.enums.RideStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideResponseDto {
    private String id;
    private String riderId;
    private String driverId;

    private Double pickupLatitude;
    private Double pickupLongitude;
    private String pickupAddress;

    private Double dropLatitude;
    private Double dropLongitude;
    private String dropAddress;

    private RideStatus status;
    private String startOtp;

    private BigDecimal estimatedFare;
    private BigDecimal actualFare;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
