package com.rideshare.ride_service.event;

import com.rideshare.ride_service.dao.OutBoxRepository;
import com.rideshare.ride_service.dao.RideRepository;
import com.rideshare.ride_service.enums.RideStatus;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
@Component
@RequiredArgsConstructor
@Slf4j
public class OutBoxPublisher {
    private final OutBoxRepository outboxRepository;
    private final KafkaTemplate<String, RideRequestEvent>kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final RideRepository rideRepository;

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publish() {
        for (OutBoxEvent e : outboxRepository.findTop10ByPublishedFalseOrderByCreatedAtAsc()) {
            try {
                RideRequestEvent event=objectMapper.readValue(e.getPayload(), RideRequestEvent.class);
                kafkaTemplate.send(e.getTopic(), e.getAggregateId(), event)
                        .get(5, TimeUnit.SECONDS);
                // wait for the broker ack
                rideRepository.updateStatus(e.getAggregateId(), RideStatus.REQUESTED, RideStatus.MATCHING);
                e.setPublished(true);
                e.setPublishedAt(LocalDateTime.now());
            } catch (Exception ex) {
                log.warn("Outbox publish failed for {}, will retry", e.getId(), ex);
                break;   // keep ordering, retry next tick
            }
        }
    }
}
