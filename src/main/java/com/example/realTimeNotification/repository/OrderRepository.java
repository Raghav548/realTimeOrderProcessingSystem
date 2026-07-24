package com.example.realTimeNotification.repository;

import com.example.realTimeNotification.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository
        extends JpaRepository<Order, Integer> {
}