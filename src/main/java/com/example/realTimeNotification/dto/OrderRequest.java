package com.example.realTimeNotification.dto;

import com.example.realTimeNotification.entity.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderRequest {

    @NotBlank
    private String customerName;

    @NotBlank
    private String productName;

    private OrderStatus status;
}