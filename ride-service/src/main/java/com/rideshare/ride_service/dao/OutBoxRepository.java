package com.rideshare.ride_service.dao;

import com.rideshare.ride_service.event.OutBoxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OutBoxRepository extends JpaRepository<OutBoxEvent,String> {
    @Query(value = "SELECT * FROM outbox_events WHERE published = false AND failed = false ORDER BY created_at ASC LIMIT 10 FOR UPDATE SKIP LOCKED",
            nativeQuery = true)
    List<OutBoxEvent> findUnpublishedBatchForUpdate();

    @Modifying
    @Query("delete from OutBoxEvent e where e.published = true and e.publishedAt < :cutoff")
    int deletePublishedBefore(@Param("cutoff") LocalDateTime cutoff);
}
