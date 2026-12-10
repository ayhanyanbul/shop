package com.shopcore.inventory.config;

import com.shopcore.events.Topics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    @Bean
    public NewTopic stockReservedTopic() {
        return TopicBuilder.name(Topics.STOCK_RESERVED).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic stockFailedTopic() {
        return TopicBuilder.name(Topics.STOCK_FAILED).partitions(3).replicas(1).build();
    }
}
