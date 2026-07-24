package com.example.realTimeNotification.controller;

import com.example.realTimeNotification.dto.OrderEvent;
import com.example.realTimeNotification.websocket.OrderEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test")
public class TestController {

    private final OrderEventPublisher publisher;

    @GetMapping
    public String send() {

        OrderEvent event = OrderEvent.builder()
                .operation("TEST")
                .order(null)
                .build();

        publisher.publish(event);

        return "sent";
    }
}