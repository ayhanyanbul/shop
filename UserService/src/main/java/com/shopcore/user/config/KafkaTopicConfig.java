package com.shopcore.user.config;

import com.shopcore.events.Topics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    @Bean
    public NewTopic userCreatedTopic() {
        return TopicBuilder.name(Topics.USER_CREATED).partitions(3).replicas(1).build();
    }

}
