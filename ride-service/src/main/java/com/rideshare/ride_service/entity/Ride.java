package com.rideshare.ride_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "rides")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class Ride {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
     private String id;
      @Column(nullable = false)
     private String rideId;
    @Column(nullable = false)
     private String driverId;
    @Column(nullable = false)
     private Double pickUpLatitude;
    @Column(nullable = false)
     private Double pickUpLongitude;
    @Column(nullable = false)
     private String pickUpAddress;
    @Column(nullable = false)
     private Double dropLatitude;
    @Column(nullable = false)
     private Double dropLongitude;
    @Column(nullable = false)
     private String dropAddress;

     private RideStatus status;
     private Double estimatedFare;
     private Double actualFare;
     private LocalDateTime createdAt;
     private LocalDateTime updatedAt;
     private LocalDateTime startedAt;
     private LocalDateTime completedAt;
}
