package com.rideshare.ride_service.service;

import com.rideshare.ride_service.dto.RideRequest;
import com.rideshare.ride_service.dto.RideResponseDto;
import com.rideshare.ride_service.event.RideNoDriverEvent;

import java.util.List;

public interface RideService{
     RideResponseDto requestRide(RideRequest rideRequest,String idempotencyKey);
     RideResponseDto getRideById(String rideId);
     List<RideResponseDto>getRidesByRider(String riderId);
     RideResponseDto startRide(String rideId,String otp);
     RideResponseDto completeRide(String rideId);
     RideResponseDto cancelRide(String rideId);
     void  updateRideWithDriver(String rideId,String driverId);
     void markNoDriverFound(RideNoDriverEvent event);
     void expireStaleMatching();
}
