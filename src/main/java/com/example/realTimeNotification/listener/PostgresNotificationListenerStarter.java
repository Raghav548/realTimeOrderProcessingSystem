package com.example.realTimeNotification.listener;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PostgresNotificationListenerStarter {

    private final PostgresNotificationListener listener;

    public PostgresNotificationListenerStarter(PostgresNotificationListener listener) {
        this.listener = listener;
    }

    @PostConstruct
    public void init() {
        listener.startListening();
    }
}