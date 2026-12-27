package com.rideshare.ride_service.service;

import com.rideshare.ride_service.dao.OutBoxRepository;
import com.rideshare.ride_service.dao.RideRepository;
import com.rideshare.ride_service.dto.RideRequest;
import com.rideshare.ride_service.dto.RideResponseDto;
import com.rideshare.ride_service.entity.Ride;
import com.rideshare.ride_service.enums.RideStatus;
import com.rideshare.ride_service.event.OutBoxEvent;
import com.rideshare.ride_service.event.RideDriverReleaseEvent;
import com.rideshare.ride_service.event.RideNoDriverEvent;
import com.rideshare.ride_service.event.RideRequestEvent;
import com.rideshare.ride_service.exception.BussinessRuleException;
import com.rideshare.ride_service.exception.RideNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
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
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String RIDE_REQUESTED_TOPIC = "ride.requested";
    private static final String RIDE_COMPLETED_TOPIC = "ride.completed";
    private static final String RIDE_CANCELLED_TOPIC = "ride.cancelled";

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
        saveOutbox(savedRide.getId(), RIDE_REQUESTED_TOPIC, event);
        return mapToResponse(savedRide);
    }

    @Override
    @Transactional
     public void updateRideWithDriver(String rideId,String driverId){
        Ride ride=rideRepository.findById(rideId).
                orElseThrow(()->new RideNotFoundException("Ride not found"));
        if (ride.getStatus() != RideStatus.REQUESTED && ride.getStatus() != RideStatus.MATCHING) {
            log.warn("Ignoring match for ride {} because status is {}", rideId, ride.getStatus());
            return;
        }
        ride.setDriverId(driverId);
        ride.setStartOtp(String.valueOf(1000 + RANDOM.nextInt(9000)));
        ride.setStatus(RideStatus.ACCEPTED);
        rideRepository.save(ride);
     }

    @Override
    @Transactional
    public void markNoDriverFound(RideNoDriverEvent event) {
        Ride ride = rideRepository.findById(event.getRideId())
                .orElseThrow(() -> new RideNotFoundException("Ride not found: " +event.getRideId()));
        if (ride.getStatus() == RideStatus.REQUESTED || ride.getStatus() == RideStatus.MATCHING) {
            ride.setStatus(RideStatus.NO_DRIVER_FOUND);
            rideRepository.save(ride);
        }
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
    public RideResponseDto startRide(String rideId,String otp) {
        Ride ride=rideRepository.findById(rideId).
                orElseThrow(()->new RideNotFoundException("Ride not found"));
        if(ride.getStatus()!=RideStatus.ACCEPTED){
            throw new BussinessRuleException("Ride can not be started if it has not ACCEPTED");
        }
        if (!ride.getStartOtp().equals(otp)) {
            throw new BussinessRuleException("Invalid ride start OTP");
        }
        ride.setStatus(RideStatus.RIDE_STARTED);
        ride.setStartedAt(LocalDateTime.now());
         Ride saved= rideRepository.save(ride);
        return mapToResponse(saved);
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
        Ride saved=rideRepository.save(ride);
        RideDriverReleaseEvent event=RideDriverReleaseEvent.builder()
                        .rideId(saved.getId())
                                .driverId(saved.getDriverId()).build();
        saveOutbox(saved.getId(), RIDE_COMPLETED_TOPIC,event);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public RideResponseDto cancelRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RideNotFoundException("Ride not found"));
        if (ride.getStatus() == RideStatus.COMPLETED
                || ride.getStatus() == RideStatus.CANCELLED
                || ride.getStatus() == RideStatus.NO_DRIVER_FOUND) {
            throw new BussinessRuleException("Ride cannot be cancelled from status: " + ride.getStatus());
        }
        ride.setStatus(RideStatus.CANCELLED);
        Ride saved = rideRepository.save(ride);
        RideDriverReleaseEvent event=RideDriverReleaseEvent.builder()
                .rideId(saved.getId())
                .driverId(saved.getDriverId()).build();
        if (saved.getDriverId() != null) {
            saveOutbox(saved.getId(), RIDE_CANCELLED_TOPIC, event);
        }
        return mapToResponse(saved);
    }
    private void saveOutbox(String aggregateId, String topic, Object event) {
        outBoxRepository.save(OutBoxEvent.builder()
                .aggregateId(aggregateId)
                .topic(topic)
                .payload(objectMapper.writeValueAsString(event))
                .published(false)
                .build());
    }
    private BigDecimal calculateEstimateFare(RideRequest request){
        // Simplified Haversine distance calculation
        double lat1 = Math.toRadians(request.getPickupLatitude());
        double lat2 = Math.toRadians(request.getDropLatitude());
        double dLat = lat2 - lat1;
        double dLon = Math.toRadians(request.getDropLongitude() - request.getPickupLongitude());

        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dLon / 2), 2);
        double distanceKm = 6371 * 2 * Math.asin(Math.sqrt(a));

        return BigDecimal.valueOf(50)
                .add(BigDecimal.valueOf(12).multiply(BigDecimal.valueOf(distanceKm)))
                .setScale(2, RoundingMode.HALF_UP);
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
