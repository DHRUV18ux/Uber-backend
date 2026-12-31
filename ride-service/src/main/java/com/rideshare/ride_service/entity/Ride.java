package com.rideshare.ride_service.entity;

import com.rideshare.ride_service.enums.RideStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rides",
indexes = {
@Index(name = "idx_rides_rider_created", columnList = "riderId, createdAt"),
@Index(name = "idx_rides_status_created", columnList = "status, createdAt")
        },
uniqueConstraints = @UniqueConstraint(
        name = "uk_ride_idempotency",
        columnNames = {"rider_id", "idempotency_key"}
))
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class Ride {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
     private String id;
      @Column(nullable = false)
     private String riderId;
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
     @Enumerated(EnumType.STRING)
     @Column(nullable = false)
     private RideStatus status;
     private BigDecimal estimatedFare;
     private BigDecimal actualFare;
     @CreationTimestamp
     private LocalDateTime createdAt;
     @UpdateTimestamp
     private LocalDateTime updatedAt;
     private LocalDateTime startedAt;
     private LocalDateTime completedAt;
    private String startOtp;
    @Version
    private Long version;

    @Column(name = "idempotency_key", length = 64)
    private String idempotencyKey;
}
