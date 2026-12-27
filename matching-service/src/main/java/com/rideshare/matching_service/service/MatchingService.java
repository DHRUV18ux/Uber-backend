package com.rideshare.matching_service.service;

import com.rideshare.matching_service.dto.NearByDriverResponseDto;
import com.rideshare.matching_service.event.RideMatchedEvent;
import com.rideshare.matching_service.event.RideNoDriverEvent;
import com.rideshare.matching_service.event.RideRequestedEvent;
import com.rideshare.matching_service.feignclient.LocationServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class MatchingService {

    private final LocationServiceClient locationServiceClient;
    private static final String RIDE_MATCHED_TOPIC="ride.matched";
    private static final List<Double> SEARCH_RADII_KM = List.of(3.0, 5.0, 10.0);
    private static final String RIDE_NO_DRIVER_TOPIC = "ride.no_driver";
    private final KafkaTemplate<String, Object> kafkaTemplate;


    //main method called when the RideRequested event is consumed from the kafka
    //1 ask the location service the nearByDrivers
    //2 score each driver and pick the best one
    public void matchDriverForRide(RideRequestedEvent event){
      NearByDriverResponseDto assignedDriver=findAndReserveDriver(event);
        if (assignedDriver == null) {
            log.warn("No available drivers found for ride {} up to 10 km", event.getRideId());
            RideNoDriverEvent noDriverEvent = RideNoDriverEvent.builder()
                    .rideId(event.getRideId())
                    .riderId(event.getRiderId())
                    .reason("NO_AVAILABLE_DRIVERS_WITHIN_10KM")
                    .build();
            publishSync(RIDE_NO_DRIVER_TOPIC, event.getRideId(), noDriverEvent);
            return;
        }
        RideMatchedEvent matchedEvent = RideMatchedEvent.builder()
                .rideId(event.getRideId())
                .riderId(event.getRiderId())
                .driverId(assignedDriver.getDriverId())
                .driverLatitude(assignedDriver.getLatitude())
                .driverLongitude(assignedDriver.getLongitude())
                .distanceToPickupKm(assignedDriver.getDistanceInKm())
                .build();
        try{
            publishSync(RIDE_MATCHED_TOPIC,event.getRideId(),matchedEvent);
            log.info("Matched ride {} with driver {}", event.getRideId(), assignedDriver.getDriverId());
        }
        catch(Exception e){
            locationServiceClient.releaseDriver(assignedDriver.getDriverId());
            throw e;
        }
    }

    private NearByDriverResponseDto findAndReserveDriver(RideRequestedEvent event){
         for(Double radius:SEARCH_RADII_KM){
             List<NearByDriverResponseDto>candidates=locationServiceClient.getNearByDrivers(event.getPickupLatitude(),
                     event.getPickupLongitude(),radius);
             for(NearByDriverResponseDto candidate:candidates){
                 if(locationServiceClient.reserveDriver(candidate.getDriverId(),event.getRideId())==true){
                     return candidate;
                 }
             }
         }
         return null;
    }

    private void publishSync(String topic,String key,Object payload){
        try{
            kafkaTemplate.send(topic,key,payload).get(5, TimeUnit.SECONDS);
        }
        catch (Exception e){
            throw new IllegalStateException("Failed to publish to " + topic + " for key " + key, e);
        }
    }

}
