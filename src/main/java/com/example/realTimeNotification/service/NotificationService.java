package com.example.realTimeNotification.service;


import com.example.realTimeNotification.dto.OrderEvent;
import com.example.realTimeNotification.dto.OrderResponse;
import com.example.realTimeNotification.entity.Order;
import com.example.realTimeNotification.repository.OrderRepository;
import com.example.realTimeNotification.websocket.OrderEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final OrderRepository repository;
    private final OrderService orderService;
    private final OrderEventPublisher publisher;

    public void notifyOrderChanged(String operation, Integer orderId) {

        OrderResponse response = null;

        if (!"DELETE".equalsIgnoreCase(operation)) {

            Order order = repository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            response = orderService.toResponse(order);
        }

        OrderEvent event = OrderEvent.builder()
                .operation(operation)
                .order(response)
                .build();

        publisher.publish(event);
    }

}