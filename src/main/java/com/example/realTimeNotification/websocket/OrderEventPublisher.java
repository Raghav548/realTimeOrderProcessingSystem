package com.example.realTimeNotification.websocket;

import com.example.realTimeNotification.dto.OrderEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public void publish(OrderEvent event) {

        messagingTemplate.convertAndSend(
                "/topic/orders",
                event
        );
    }
}