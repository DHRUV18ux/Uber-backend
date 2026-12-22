package com.rideshare.matching_service.service;

import com.rideshare.matching_service.dto.NearByDriverResponseDto;
import com.rideshare.matching_service.event.RideMatchedEvent;
import com.rideshare.matching_service.event.RideRequestedEvent;
import com.rideshare.matching_service.feignclient.LocationServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class MatchingService {

    private final LocationServiceClient locationServiceClient;
    private static final String RIDE_MATCHED_TOPIC="ride.matched";
    private static final Double DEFAULT_SEARCH_RADIUS_KM=5.0;
    private final KafkaTemplate<String, RideMatchedEvent> kafkaTemplate;


    //main method called when the RideRequested event is consumed from the kafka
    //1 ask the location service the nearByDrivers
    //2 score each driver and pick the best one
    public void matchDriverForRide(RideRequestedEvent event){
        List<NearByDriverResponseDto> nearByDrivers=locationServiceClient.getNearByDrivers(
                event.getPickupLatitude(),
                event.getPickupLongitude(),
                DEFAULT_SEARCH_RADIUS_KM
        );
        if(nearByDrivers.isEmpty()){
            log.warn("No drivers found near ride ");
            return ;
        }
        Optional<NearByDriverResponseDto>bestDriver=findBestDriver(nearByDrivers);
        if(bestDriver.isEmpty()){
            log.warn("could not find the suitable driver for the ride ");
            return ;
        }

        NearByDriverResponseDto assignedDriver=bestDriver.get();
        RideMatchedEvent matchedEvent=RideMatchedEvent.builder()
                .rideId(event.getRideId())
                .riderId(event.getRiderId())
                .driverId(assignedDriver.getDriverId())
                .driverLatitude(assignedDriver.getLatitude())
                .driverLongitude(assignedDriver.getLongitude())
                .distanceToPickupKm(assignedDriver.getDistanceInkm())
                .build();
      try {
          kafkaTemplate.send(RIDE_MATCHED_TOPIC, event.getRideId(), matchedEvent);
      }
        catch (Exception e) {
            throw new IllegalStateException("Failed to publish ride.matched for ride " + event.getRideId(), e);
        }
        log.info("RideMatchedEvent published");
    }



    private Optional<NearByDriverResponseDto> findBestDriver(List<NearByDriverResponseDto> drivers) {

        double distanceWeight = 0.7;
        double ratingWeight = 0.3;

        NearByDriverResponseDto bestDriver = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (NearByDriverResponseDto driver : drivers) {
            double rating = 4.0 + Math.random();
            double distanceScore = 1.0 - (driver.getDistanceInkm() / DEFAULT_SEARCH_RADIUS_KM); // 1 = at pickup, 0 = at edge
            double ratingScore = rating / 5.0;                                                  // 0 to 1

            double score = distanceScore * distanceWeight + ratingScore * ratingWeight;


            if (score > bestScore) {
                bestScore = score;
                bestDriver = driver;
            }
        }

        return Optional.ofNullable(bestDriver);
    }

}
