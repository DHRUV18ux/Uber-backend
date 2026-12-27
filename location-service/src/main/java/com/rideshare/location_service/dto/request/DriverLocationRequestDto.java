package com.rideshare.location_service.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class DriverLocationRequestDto {
    @NotBlank(message = "driverId is required")
    private String driverId;

    @NotNull(message = "latitude is required")
    @DecimalMin(value = "-85.05112878", message = "latitude must be >= -85.05112878")
    @DecimalMax(value = "85.05112878", message = "latitude must be <= 85.05112878")
    private Double latitude;

    @NotNull(message = "longitude is required")
    @DecimalMin(value = "-180.0", message = "longitude must be >= -180.0")
    @DecimalMax(value = "180.0", message = "longitude must be <= 180.0")
    private Double longitude;
}
