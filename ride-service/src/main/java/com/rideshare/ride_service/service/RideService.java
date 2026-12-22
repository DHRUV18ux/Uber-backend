package com.rideshare.ride_service.service;

import com.rideshare.ride_service.dto.RideRequest;
import com.rideshare.ride_service.dto.RideResponseDto;

import java.util.List;

public interface RideService{
     RideResponseDto requestRide(RideRequest rideRequest);
     RideResponseDto getRideById(String rideId);
     List<RideResponseDto>getRidesByRider(String riderId);
     RideResponseDto startRide(String rideId);
     RideResponseDto completeRide(String rideId);
     RideResponseDto cancelRide(String rideId);
     void  updateRideWithDriver(String rideId,String driverId);
}
