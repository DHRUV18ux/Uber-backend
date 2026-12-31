package com.rideshare.ride_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class KafkaConfig {

    //Topic where Ride Service published ride request
    // Matching Service subcribers to this topic

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String,String> template){
        var recoverer=new DeadLetterPublishingRecoverer(template,
                (record,ex)->new TopicPartition(record.topic()+"DLT",-1));
        var backOff = new ExponentialBackOff(1000L, 2.0);
        backOff.setMaxElapsedTime(30_000L);
        var handler = new DefaultErrorHandler(recoverer, backOff);
        handler.addNotRetryableExceptions(JacksonException.class);
        return handler;
    }

    @Bean
    public NewTopic rideRequestedTopic(){
        return TopicBuilder.name("ride.requested")
                .partitions(3)
                .replicas(1)
                .build();
    }
    @Bean
    public NewTopic rideRequestedDlt(){
        return TopicBuilder.name("ride.requested.DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }

    //Topic where Matching Service publishes match results
    // Ride Service subscribers to this topic

    @Bean
    public NewTopic rideMatchedTopic(){
        return TopicBuilder.name("ride.matched")
                .partitions(3)
                .replicas(1)
                .build();
    }
    @Bean
    public NewTopic rideMatchedDlt(){
        return TopicBuilder.name("ride.matched.DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic rideNoDriverTopic(){
        return TopicBuilder.name("ride.no_driver")
                .partitions(3)
                .replicas(1)
                .build();
    }
    @Bean
    public NewTopic rideNoDriverDlt(){
        return TopicBuilder.name("ride.no_driver.DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }
    @Bean
    public NewTopic rideCompletedTopic(){
        return TopicBuilder.name("ride.completed")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic rideCompletedDlt(){
        return TopicBuilder.name("ride.completed.DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic rideCancelledTopic(){
        return TopicBuilder.name("ride.cancelled")
                .partitions(3)
                .replicas(1)
                .build();
    }


    @Bean
    public NewTopic rideCancelledDlt(){
        return TopicBuilder.name("ride.cancelled.DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic driverReleaseTopic(){
        return TopicBuilder.name("ride.driver_release")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic driverReleaseDlt(){
        return TopicBuilder.name("ride.driver_release.DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }

}
