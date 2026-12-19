package com.rideshare.ride_service.dto;

import jakarta.validation.constraints.*;
import lombok.*;


@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RideRequest {

    @NotBlank(message = "riderId is required")
    private String riderId;

    @NotNull(message = "pickupLatitude is required")
    @DecimalMin(value = "-90.0", message = "pickupLatitude must be >= -90")
    @DecimalMax(value = "90.0", message = "pickupLatitude must be <= 90")
    private Double pickupLatitude;

    @NotNull(message = "pickupLongitude is required")
    @DecimalMin(value = "-180.0", message = "pickupLongitude must be >= -180")
    @DecimalMax(value = "180.0", message = "pickupLongitude must be <= 180")
    private Double pickupLongitude;

    @NotBlank(message = "pickupAddress is required")
    @Size(max = 255, message = "pickupAddress must be at most 255 characters")
    private String pickupAddress;

    @NotNull(message = "dropLatitude is required")
    @DecimalMin(value = "-90.0", message = "dropLatitude must be >= -90")
    @DecimalMax(value = "90.0", message = "dropLatitude must be <= 90")
    private Double dropLatitude;

    @NotNull(message = "dropLongitude is required")
    @DecimalMin(value = "-180.0", message = "dropLongitude must be >= -180")
    @DecimalMax(value = "180.0", message = "dropLongitude must be <= 180")
    private Double dropLongitude;

    @NotBlank(message = "dropAddress is required")
    @Size(max = 255, message = "dropAddress must be at most 255 characters")
    private String dropAddress;
}
