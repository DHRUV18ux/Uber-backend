package com.rideshare.ride_service.event;

import com.rideshare.ride_service.dao.OutBoxRepository;
import com.rideshare.ride_service.dao.RideRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
@Component
@RequiredArgsConstructor
@Slf4j
public class OutBoxPublisher {
    private final OutBoxRepository outboxRepository;
    private final KafkaTemplate<String, String >kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final RideRepository rideRepository;
    private static final int MAX_RETRIES = 5;

    @Scheduled(fixedDelay = 1000)
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void publish() {
        for (OutBoxEvent e : outboxRepository.findUnpublishedBatchForUpdate()) {
            try {
                kafkaTemplate.send(e.getTopic(), e.getAggregateId(), e.getPayload())
                        .get(5, TimeUnit.SECONDS);
                e.setPublished(true);
                e.setPublishedAt(LocalDateTime.now());
            }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
            catch (Exception ex) {
                int attempts = e.getRetryCount() + 1;
                e.setRetryCount(attempts);
                if (attempts >= MAX_RETRIES) {
                    e.setFailed(true);
                    log.error("Outbox event {} exceeded {} retries, marking FAILED", e.getId(), MAX_RETRIES, ex);
                } else {
                    log.warn("Outbox publish failed for {} (attempt {}/{}), will retry", e.getId(), attempts, MAX_RETRIES, ex);
                    return;
                }
            }
        }
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanUp() {
        outboxRepository.deletePublishedBefore(LocalDateTime.now().minusDays(7));
    }
}
