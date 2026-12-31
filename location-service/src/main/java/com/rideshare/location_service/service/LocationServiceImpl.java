package com.rideshare.location_service.service;

import com.rideshare.location_service.dto.request.DriverLocationRequestDto;
import com.rideshare.location_service.dto.response.NearByDriverResponseDto;
import com.rideshare.location_service.dto.response.ReservationResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.connection.RedisScriptingCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;


import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService{

     private final RedisTemplate<String,String>redisTemplate;
     //Redis key for all drivers locations
     private static final String DRIVERS_GEO_KEY="drivers:locations";
     private static final String HEARTBEAT_PREFIX="driver:heartbeat:";
     private static final String LOCK_PREFIX="driver:lock:";
     private static final Duration HEARTBEAT_TTL=Duration.ofSeconds(30);
     private static final Duration LOCK_TTL=Duration.ofHours(12);
    private static final String RIDE_PREFIX = "ride:driver:";

   //Redis Luas scripts
    private static final RedisScript<Long>RESERVE=new DefaultRedisScript<>("""
            local held = redis.call('GET',KEYS[2])
                    if held then 
                     if held==ARGV[2] then return 1 else return 0 end
                     end
                     if redis.call('SET',KEYS[1],ARGV[1],'NX','PX',ARGV[3]) then 
                       redis.call('SET',KEYS[2],ARGV[2],'PX',ARGV[3])
                       return 1
                       end
                       return 0
                    """,Long.class);


    private static final RedisScript<Long>RELEASE=new DefaultRedisScript<>("""
            local driver=redis.call('GET',KEYS[1])
            if not driver then return 0 end
            local lock=ARGV[2] .. driver
            if redis.call('GET',lock)==ARGV[1] then 
            redis.call('DEL',lock)
            end
            redis.call('DEL', KEYS[1])
                        return 1
                        """, Long.class);


     //update drivers locations in redis , called every 3 sec by drivers phone,
     // maps to Redis  GEOADD command
    @Override
    public void updateDriverLocation(DriverLocationRequestDto driverLocationRequestDto) {
       log.debug("Updating location for driver {}",driverLocationRequestDto.getDriverId());
       //Longitude first then the latitude -GEOSPATIAL STANDARD
        Point driverPoint=new Point(driverLocationRequestDto.getLongitude(),
                driverLocationRequestDto.getLatitude());
         redisTemplate.opsForGeo().add(DRIVERS_GEO_KEY,driverPoint,
                 driverLocationRequestDto.getDriverId());
         redisTemplate.opsForValue().
                 set(HEARTBEAT_PREFIX+driverLocationRequestDto.getDriverId(),"1",HEARTBEAT_TTL);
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
                                .limit(15)
                );

        List<NearByDriverResponseDto> nearByDrivers = new ArrayList<>();
        if (result == null) {
            return nearByDrivers;
        }
            // Iterate over every geographical result
        for (GeoResult<RedisGeoCommands.GeoLocation<String>> r
                    : result.getContent()) {
            // Get individual driver's location
            RedisGeoCommands.GeoLocation<String> location = r.getContent();
            String driverId=location.getName();
            if(!Boolean.TRUE.equals(redisTemplate.hasKey(HEARTBEAT_PREFIX+driverId))){
                redisTemplate.opsForGeo().remove(DRIVERS_GEO_KEY,driverId);
                continue;
            }
            if(Boolean.TRUE.equals(redisTemplate.hasKey(LOCK_PREFIX+driverId))){
                continue;
            }
            NearByDriverResponseDto dto = new NearByDriverResponseDto(
                                driverId,
                                location.getPoint().getY(),
                                location.getPoint().getX(),
                                r.getDistance().getValue()
                        );
                nearByDrivers.add(dto);
            }
        log.info("Found {} Drivers nearBy",nearByDrivers.size());
        return nearByDrivers;
    }

    // Remove driver when they go offline , Maps to Redis ZREM command
    @Override
    public void removeDriver(String driverId) {
    log.info("Removing driver:{}",driverId);
    redisTemplate.opsForGeo().remove(DRIVERS_GEO_KEY,driverId);
    redisTemplate.delete(HEARTBEAT_PREFIX + driverId);
    // we will not delete the lock here cuz going offline mid-trip must not unlock an active ride
    }

    @Override
    public boolean reserveDriver(String driverId, String rideId) {
      Long ok=redisTemplate.execute(
              RESERVE,
              List.of(LOCK_PREFIX+driverId,RIDE_PREFIX+rideId),
              rideId,driverId,String.valueOf(LOCK_TTL.toMillis()));
        return Long.valueOf(1L).equals(ok);
    }

    @Override
    public void releaseDriver(String rideId) {
        Long released = redisTemplate.execute(RELEASE, List.of(RIDE_PREFIX + rideId), rideId, LOCK_PREFIX);
        log.info("Release script for ride {} returned {}", rideId, released);
    }

    @Override
    public ReservationResponseDto findReservedDriver(String rideId) {
        String driverId = redisTemplate.opsForValue().get(RIDE_PREFIX + rideId);
        if (driverId == null) {
            return new ReservationResponseDto(null, null, null);
        }
        List<Point> positions = redisTemplate.opsForGeo().position(DRIVERS_GEO_KEY, driverId);
        Point p = (positions != null && !positions.isEmpty()) ? positions.get(0) : null;
        return new ReservationResponseDto(driverId, p != null ? p.getY() : null, p != null ? p.getX() : null);
    }
}
