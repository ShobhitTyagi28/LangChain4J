package com.LangChan4JLarning.dao;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "orders")
@Data
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String currentLocation;
    private String customerName;
    private LocalDate expectedDelivery; // may be null
    @Column(name = "order_id", unique = true)
    private String orderId;
    private String paymentStatus;
    private String productName;
    private String status;
    private BigDecimal totalAmount;
}

