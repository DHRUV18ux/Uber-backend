package com.rideshare.location_service.service;


import com.rideshare.location_service.dto.request.DriverLocationRequestDto;
import com.rideshare.location_service.dto.response.NearByDriverResponseDto;
import com.rideshare.location_service.dto.response.ReservationResponseDto;

import java.util.List;

public interface LocationService {

      void updateDriverLocation(DriverLocationRequestDto driverLocationRequestDto);
      List<NearByDriverResponseDto>findNearByDrivers(Double latitude,Double longitude,Double radius);
      void removeDriver(String driverId);
      boolean reserveDriver(String driverId, String rideId);
      void releaseDriver(String rideId);
      ReservationResponseDto findReservedDriver(String rideId);
}
