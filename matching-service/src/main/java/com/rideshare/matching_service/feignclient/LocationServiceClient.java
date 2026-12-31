package com.rideshare.matching_service.feignclient;

import com.rideshare.matching_service.dto.NearByDriverResponseDto;
import com.rideshare.matching_service.dto.ReservationResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name="location-service",url="${location.service.url}")
public interface LocationServiceClient {

    @GetMapping("/api/v1/locations/drivers/nearby")
    List<NearByDriverResponseDto> getNearByDrivers(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5.0") Double radius);

    @PostMapping("/api/v1/locations/drivers/{driverId}/reserve")
    boolean reserveDriver(@PathVariable String driverId, @RequestParam String rideId);

    @GetMapping("/api/v1/locations/rides/{rideId}/reservation")
    ReservationResponseDto getReservation(@PathVariable String rideId);
}
