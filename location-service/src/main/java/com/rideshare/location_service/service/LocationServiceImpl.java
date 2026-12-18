package com.rideshare.location_service.service;

import com.rideshare.location_service.dto.request.DriverLocationRequestDto;
import com.rideshare.location_service.dto.response.NearByDriverResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService{

    private final RedisTemplate<String,String>redisTemplate;

     //Redis key for all drivers locations
     private static final String DRIVERS_GEO_KEY="drivers:locations";
     //update drivers locations in redis , called every 3 sec by drivers phone,
     // maps to Redis  GEOADD command
    @Override
    public void updateDriverLocation(DriverLocationRequestDto driverLocationRequestDto) {
       log.info("Updating location for driver {}",driverLocationRequestDto.getDriverId());
       //Longitude first then the latitude -GEOSPATIAL STANDARD
        Point driverPoint=new Point(driverLocationRequestDto.getLongitude(),
                driverLocationRequestDto.getLatitude());

         redisTemplate.opsForGeo().add(DRIVERS_GEO_KEY,driverPoint,
                 driverLocationRequestDto.getDriverId());
         log.info("Location updated for driver :{}",driverLocationRequestDto.getDriverId());
    }
    //Find nearBy drivers within given radius ,called by Matching service on ride request,
    // map to redis GeoRadius command
    @Override
    public List<NearByDriverResponseDto> findNearByDrivers(Double latitude, Double longitude, Double radius) {
        log.info("Finding drivers near lat:{} long: {} within :{}Km", latitude, longitude, radius);
        Circle searchArea = new Circle(
                new Point(longitude, latitude),
                new Distance(radius, Metrics.KILOMETERS)
        );
        GeoResults<RedisGeoCommands.GeoLocation<String>> result =
                redisTemplate.opsForGeo().radius(
                        DRIVERS_GEO_KEY,
                        searchArea,
                        RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                                .includeCoordinates()
                                .includeDistance()
                                .sortAscending()
                                .limit(10)
                );
        List<NearByDriverResponseDto> nearByDrivers = new ArrayList<>();
        if (result != null) {
            // Iterate over every geographical result
            for (GeoResult<RedisGeoCommands.GeoLocation<String>> r
                    : result.getContent()) {

                // Get individual driver's location
                RedisGeoCommands.GeoLocation<String> location =
                        r.getContent();

                // Create response DTO
                NearByDriverResponseDto dto =
                        new NearByDriverResponseDto(
                                location.getName(),
                                location.getPoint().getY(),
                                location.getPoint().getX(),
                                r.getDistance().getValue()
                        );
                nearByDrivers.add(dto);
            }
        }
        log.info("Found {} Drivers nearBy",nearByDrivers.size());
        return nearByDrivers;
    }
    // Remove driver when they go offline , Maps to Redis ZREM command
    @Override
    public void removeDriver(String driverId) {
    log.info("Removing driver:{}",driverId);
    redisTemplate.opsForGeo().remove(DRIVERS_GEO_KEY,driverId);
    }
}
