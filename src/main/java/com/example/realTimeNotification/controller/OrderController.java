package com.example.realTimeNotification.controller;

import com.example.realTimeNotification.dto.OrderRequest;
import com.example.realTimeNotification.dto.OrderResponse;
import com.example.realTimeNotification.entity.Order;
import com.example.realTimeNotification.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;

    @PostMapping
    public OrderResponse create(@RequestBody @Valid OrderRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<OrderResponse> getAll() {
        return service.getAll();
    }

    @PutMapping("/{id}")
    public OrderResponse update(
            @PathVariable Integer id,
            @RequestBody @Valid OrderRequest request) {

        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        service.delete(id);

        return ResponseEntity.noContent().build();
    }
}
