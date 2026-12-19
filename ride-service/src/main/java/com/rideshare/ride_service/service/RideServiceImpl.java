package com.rideshare.ride_service.service;

import com.rideshare.ride_service.dao.OutBoxRepository;
import com.rideshare.ride_service.dao.RideRepository;
import com.rideshare.ride_service.dto.RideRequest;
import com.rideshare.ride_service.dto.RideResponseDto;
import com.rideshare.ride_service.entity.Ride;
import com.rideshare.ride_service.enums.RideStatus;
import com.rideshare.ride_service.event.OutBoxEvent;
import com.rideshare.ride_service.event.RideRequestEvent;
import com.rideshare.ride_service.exception.BussinessRuleException;
import com.rideshare.ride_service.exception.RideNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RideServiceImpl implements RideService{
     private  final RideRepository rideRepository;
     private final OutBoxRepository outBoxRepository;
    private final ObjectMapper objectMapper;
    private static final String RIDE_REQUESTED_TOPIC = "ride.requested";

    //create ride in DB with REQUESTED STATUS
    @Override
    @Transactional
    public RideResponseDto requestRide(RideRequest rideRequest) {
        log.info("New ride request from rider: {}", rideRequest.getRiderId());
        Ride ride=Ride.builder()
                .riderId(rideRequest.getRiderId())
                .pickUpLongitude(rideRequest.getPickupLongitude())
                .pickUpLatitude(rideRequest.getPickupLatitude())
                .pickUpAddress(rideRequest.getPickupAddress())
                .dropLongitude(rideRequest.getDropLongitude())
                .dropLatitude(rideRequest.getDropLatitude())
                .dropAddress(rideRequest.getDropAddress())
                .estimatedFare(calculateEstimateFare(rideRequest))
                .status(RideStatus.REQUESTED)
                .build();
        Ride savedRide = rideRepository.save(ride);

        RideRequestEvent event = new RideRequestEvent(
                savedRide.getId(),
                savedRide.getRiderId(),
                savedRide.getPickUpLatitude(),
                savedRide.getPickUpLongitude(),
                savedRide.getPickUpAddress(),
                savedRide.getDropLatitude(),
                savedRide.getDropLongitude(),
                savedRide.getDropAddress()
        );
        outBoxRepository.save(OutBoxEvent.builder()
                .aggregateId(savedRide.getId())
                .topic(RIDE_REQUESTED_TOPIC)
                .payload(objectMapper.writeValueAsString(event))        // objectMapper.writeValueAsString
                .published(false)
                .build());
        return mapToResponse(savedRide);
    }

    @Transactional
     public void updateRideWithDriver(String rideId,String driverId){
        Ride ride=rideRepository.findById(rideId).
                orElseThrow(()->new RideNotFoundException("Ride not found"));
        ride.setDriverId(driverId);
        ride.setStatus(RideStatus.ACCEPTED);
        rideRepository.save(ride);
     }

    @Override
    public RideResponseDto getRideById(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RideNotFoundException("Ride not found"));
        return mapToResponse(ride);
    }

    @Override
    public List<RideResponseDto> getRidesByRider(String riderId) {
        return rideRepository.findByRiderIdOrderByCreatedAtDesc(riderId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RideResponseDto startRide(String rideId) {
        Ride ride=rideRepository.findById(rideId).
                orElseThrow(()->new RideNotFoundException("Ride not found"));
        if(ride.getStatus()!=RideStatus.ACCEPTED){
            throw new BussinessRuleException("Ride can not be started if it has not ACCEPTED");
        }
        ride.setStatus(RideStatus.RIDE_STARTED);
        ride.setStartedAt(LocalDateTime.now());
        rideRepository.save(ride);
        return mapToResponse(ride);
    }

    @Override
    @Transactional
    public RideResponseDto completeRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RideNotFoundException("Ride not found"));

        if(ride.getStatus() != RideStatus.RIDE_STARTED){
            throw new BussinessRuleException("Ride cannot be completed. Current status: "+ride.getStatus());
        }
        ride.setStatus(RideStatus.COMPLETED);
        ride.setCompletedAt(LocalDateTime.now());
        ride.setActualFare(ride.getEstimatedFare());
        rideRepository.save(ride);

        return mapToResponse(ride);
    }

    @Override
    @Transactional
    public RideResponseDto cancelRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RideNotFoundException("Ride not found"));

        ride.setStatus(RideStatus.CANCELLED);
        rideRepository.save(ride);
        return mapToResponse(ride);
    }
    private double calculateEstimateFare(RideRequest request){
        // Simplified Haversine distance calculation
        double lat1 = Math.toRadians(request.getPickupLatitude());
        double lat2 = Math.toRadians(request.getDropLatitude());

        double lon1 = Math.toRadians(request.getPickupLongitude());
        double lon2 = Math.toRadians(request.getDropLongitude());

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double a =Math.pow(Math.sin(dLat / 2), 2)
                +Math.cos(lat1) * Math.cos(lat2)
                *Math.pow(Math.sin(dLon / 2), 2);

        double c = 2 * Math.asin(Math.sqrt(a));
        double dustanceKm = 6371 * c;

        //Base fare: 50Rs + 12Rs. perKm
        double fare = 50 + (dustanceKm * 12);
        return Math.round(fare * 100.0) / 100.0;
    }


    private RideResponseDto mapToResponse(Ride ride) {
        RideResponseDto response = new RideResponseDto();
        response.setId(ride.getId());
        response.setRiderId(ride.getRiderId());
        response.setDriverId(ride.getDriverId());
        response.setPickupLatitude(ride.getPickUpLatitude());
        response.setPickupLongitude(ride.getPickUpLongitude());
        response.setPickupAddress(ride.getPickUpAddress());
        response.setDropLatitude(ride.getDropLatitude());
        response.setDropLongitude(ride.getDropLongitude());
        response.setDropAddress(ride.getDropAddress());
        response.setStatus(ride.getStatus());
        response.setEstimatedFare(ride.getEstimatedFare());
        response.setActualFare(ride.getActualFare());
        response.setCreatedAt(ride.getCreatedAt());
        response.setStartedAt(ride.getStartedAt());
        response.setCompletedAt(ride.getCompletedAt());
        return response;
    }
}
