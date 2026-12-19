package com.LangChan4JLarning.dao;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "shipment_tracking")
@Data
public class ShipmentTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "order_id", nullable = false, length = 30)
    private String orderId;

    @Column(name = "carrier", nullable = false, length = 50)
    private String carrier;

    @Column(name = "tracking_number", nullable = false, length = 50)
    private String trackingNumber;

    @Column(name = "current_location", length = 100)
    private String currentLocation;

    @Column(name = "estimated_delivery")
    private LocalDate estimatedDelivery;

    @Column(name = "shipment_status", nullable = false, length = 50)
    private String shipmentStatus;
}




