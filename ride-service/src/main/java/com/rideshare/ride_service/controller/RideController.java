package com.rideshare.ride_service.controller;

import com.rideshare.ride_service.dto.RideRequest;
import com.rideshare.ride_service.dto.RideResponseDto;
import com.rideshare.ride_service.service.RideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rides")
@Slf4j
@RequiredArgsConstructor
public class RideController {

     private final RideService rideService;

     //Rider request a new ride
     @PostMapping("/request")
     public ResponseEntity<RideResponseDto> request(
             @Valid @RequestBody RideRequest rideRequest,
             @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
         return new ResponseEntity<>(rideService.requestRide(rideRequest, idempotencyKey), HttpStatus.CREATED);
     }
     @GetMapping("/{rideId}")
     public ResponseEntity<RideResponseDto>getRideById(@PathVariable String rideId){
         return new ResponseEntity<>(rideService.getRideById(rideId),HttpStatus.OK);
     }

     @GetMapping("/rider/{riderId}")
     public ResponseEntity<List<RideResponseDto>>getRidesByRider(@PathVariable String riderId){
         return new ResponseEntity<>(rideService.getRidesByRider(riderId),HttpStatus.OK);
     }

     //Driver Starts the ride
     @PutMapping("/{rideId}/start")
    public ResponseEntity<RideResponseDto>startedRide(@PathVariable String rideId,@RequestParam String otp){
         return new ResponseEntity<>(rideService.startRide(rideId,otp),HttpStatus.OK);
    }
    @PutMapping("/{rideId}/complete")
    public ResponseEntity<RideResponseDto>completedRide(@PathVariable String rideId){
        return new ResponseEntity<>(rideService.completeRide(rideId),HttpStatus.OK);
    }
    @PutMapping("/{rideId}/cancel")
    public ResponseEntity<RideResponseDto>cancelledRide(@PathVariable String rideId){
        return new ResponseEntity<>(rideService.cancelRide(rideId),HttpStatus.OK);
    }

}
