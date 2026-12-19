package com.rideshare.ride_service.dao;

import com.rideshare.ride_service.entity.Ride;
import com.rideshare.ride_service.enums.RideStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride,String> {
    @Modifying
    @Query("update Ride r set r.status = :to where r.id = :id and r.status = :from")
    int updateStatus(@Param("id") String id,
                     @Param("from") RideStatus from,
                     @Param("to") RideStatus to);

    List<Ride> findByRiderIdOrderByCreatedAtDesc(String riderId);
}
