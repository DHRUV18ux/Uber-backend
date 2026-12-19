package com.rideshare.ride_service.dao;

import com.rideshare.ride_service.event.OutBoxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutBoxRepository extends JpaRepository<OutBoxEvent,String> {
    List<OutBoxEvent> findTop10ByPublishedFalseOrderByCreatedAtAsc();
}
