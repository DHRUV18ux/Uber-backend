package com.rideshare.ride_service.dao;

import com.rideshare.ride_service.entity.Ride;
import com.rideshare.ride_service.enums.RideStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface RideRepository extends JpaRepository<Ride,String> {
    List<Ride> findByRiderIdOrderByCreatedAtDesc(String riderId);
    Optional<Ride> findByRiderIdAndIdempotencyKey(String riderId, String idempotencyKey);
    List<Ride> findTop50ByStatusAndCreatedAtBefore(RideStatus status, LocalDateTime cutoff);
}
