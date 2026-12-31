package com.rideshare.ride_service.event;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "outbox_events",
        indexes = @Index(name = "idx_outbox_pending", columnList = "published, failed, created_at"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutBoxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String aggregateId;   // rideId, used as the Kafka key
    @Column(nullable = false)
    private String topic;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload; // JSON
    @Column(nullable = false)
    private boolean published;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @Column(name = "published_at")
    private LocalDateTime publishedAt;


    @Column(nullable = false)
    private boolean failed;

    @Column(nullable = false)
    private int retryCount;
}
