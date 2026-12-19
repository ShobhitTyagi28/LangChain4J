package com.LangChan4JLarning.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ShipmentTrackingDTO {

    private Integer id;

    private String orderId;

    private String carrier;

    private String trackingNumber;

    private String currentLocation;

    private LocalDate estimatedDelivery;

    private String shipmentStatus;
}