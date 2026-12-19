package com.LangChan4JLarning.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OrdersDto {
    private Long id;
    private String currentLocation;
    private String customerName;
    private LocalDate expectedDelivery; // may be null
    private String orderId;
    private String paymentStatus;
    private String productName;
    private String status;
    private BigDecimal totalAmount;
}
