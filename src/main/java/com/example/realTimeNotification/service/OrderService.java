package com.example.realTimeNotification.service;

import com.example.realTimeNotification.dto.OrderRequest;
import com.example.realTimeNotification.dto.OrderResponse;
import com.example.realTimeNotification.entity.Order;
import com.example.realTimeNotification.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;

    public OrderResponse create(OrderRequest request) {
                Order order = Order.builder()
                .customerName(request.getCustomerName())
                .productName(request.getProductName())
                .status(request.getStatus())
                .build();

        return toResponse(repository.save(order));
    }

    public List<OrderResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public OrderResponse update(Integer id, OrderRequest request) {

        Order order = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setCustomerName(request.getCustomerName());
        order.setProductName(request.getProductName());
        order.setStatus(request.getStatus());

        return toResponse(repository.save(order));
    }

    public void delete(Integer id) {

        repository.deleteById(id);
    }


    public OrderResponse toResponse(Order order) {

        return OrderResponse.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .productName(order.getProductName())
                .status(order.getStatus())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}