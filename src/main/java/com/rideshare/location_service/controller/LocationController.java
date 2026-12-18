package com.rideshare.location_service.controller;

import com.rideshare.location_service.dto.request.DriverLocationRequestDto;
import com.rideshare.location_service.dto.response.NearByDriverResponseDto;
import com.rideshare.location_service.service.LocationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@Slf4j
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    //driver phone call this every 3 sec
    @PostMapping("/drivers/update")
    public ResponseEntity<String> upDateDriverLocation(@RequestBody DriverLocationRequestDto driverLocationRequestDto){
          locationService.updateDriverLocation(driverLocationRequestDto);
          return  new ResponseEntity<>("Driver location got updated",HttpStatus.OK);
    }

    //matching service call this when ride is requested
    @GetMapping("/drivers/nearby")
    public ResponseEntity<List<NearByDriverResponseDto>>
    getNearByDrivers(@RequestParam Double latitude, @RequestParam Double longitude,
                     @RequestParam(defaultValue = "5.0") Double radius){
        return new ResponseEntity<>(locationService.findNearByDrivers(latitude, longitude,radius),HttpStatus.OK);
    }

    //called when driver got offline
    @DeleteMapping("/drivers/{driverId}")
    public ResponseEntity<String>removeDriver(@PathVariable String driverId){
         locationService.removeDriver(driverId);
         return new ResponseEntity<>("Driver removed successfully",HttpStatus.OK);
    }
}
