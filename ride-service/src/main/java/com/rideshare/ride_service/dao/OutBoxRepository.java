package com.rideshare.ride_service.dao;

import com.rideshare.ride_service.event.OutBoxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutBoxRepository extends JpaRepository<OutBoxEvent,String> {
    @Query(value = "SELECT * FROM outbox_events WHERE published = false ORDER BY created_at ASC LIMIT 10 FOR UPDATE SKIP LOCKED",
            nativeQuery = true)
    List<OutBoxEvent> findUnpublishedBatchForUpdate();
}
