package com.example.studentmanagement.student.event;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfiguration {
    @Bean
    NewTopic studentRegisteredTopic() {
        return TopicBuilder.name(StudentEventPublisher.STUDENT_REGISTERED_TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic studentDeletedTopic() {
        return TopicBuilder.name(StudentEventPublisher.STUDENT_DELETED_TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic marksUpdatedTopic() {
        return TopicBuilder.name("marks.updated").partitions(1).replicas(1).build();
    }
}
