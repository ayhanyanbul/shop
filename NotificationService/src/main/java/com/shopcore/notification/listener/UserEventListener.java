package com.shopcore.notification.listener;

import com.shopcore.events.Topics;
import com.shopcore.events.UserCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserEventListener {

    @KafkaListener(topics = Topics.USER_CREATED)
    public void onUserCreated(UserCreatedEvent event) {
        log.info("Hoş geldin e-postası gönderiliyor: userId={}, username={}, email={}",
                event.userId(), event.username(), event.email());
    }
}