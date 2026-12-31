package com.rideshare.matching_service.service;

import com.rideshare.matching_service.dto.NearByDriverResponseDto;
import com.rideshare.matching_service.dto.ReservationResponseDto;
import com.rideshare.matching_service.event.RideMatchedEvent;
import com.rideshare.matching_service.event.RideNoDriverEvent;
import com.rideshare.matching_service.event.RideRequestedEvent;
import com.rideshare.matching_service.feignclient.LocationServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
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
                    .eventId(UUID.randomUUID().toString())
                    .rideId(event.getRideId())
                    .riderId(event.getRiderId())
                    .reason("NO_AVAILABLE_DRIVERS_WITHIN_10KM")
                    .build();
            publishSync(RIDE_NO_DRIVER_TOPIC, event.getRideId(), noDriverEvent);
            return;
        }
        RideMatchedEvent matchedEvent = RideMatchedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .rideId(event.getRideId())
                .riderId(event.getRiderId())
                .driverId(assignedDriver.getDriverId())
                .driverLatitude(assignedDriver.getLatitude())
                .driverLongitude(assignedDriver.getLongitude())
                .distanceToPickupKm(assignedDriver.getDistanceInKm())
                .build();
        publishSync(RIDE_MATCHED_TOPIC, event.getRideId(), matchedEvent);
        log.info("Matched ride {} with driver {}", event.getRideId(), assignedDriver.getDriverId());
    }

    private NearByDriverResponseDto findAndReserveDriver(RideRequestedEvent event){

        ReservationResponseDto held = locationServiceClient.getReservation(event.getRideId());
        if (held != null && held.getDriverId() != null) {
            return NearByDriverResponseDto.builder()
                    .driverId(held.getDriverId())
                    .latitude(held.getLatitude())
                    .longitude(held.getLongitude())
                    .distanceInKm(calculateDistanceKm(
                            event.getPickupLatitude(), event.getPickupLongitude(),
                            held.getLatitude(), held.getLongitude()))
                    .build();
        }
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

    private Double calculateDistanceKm(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return null;
        }
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLon / 2), 2);
        return 6371 * 2 * Math.asin(Math.min(1.0, Math.sqrt(a)));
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
