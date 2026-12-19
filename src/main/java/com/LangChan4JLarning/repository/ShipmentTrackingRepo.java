package com.LangChan4JLarning.repository;

import com.LangChan4JLarning.dao.ShipmentTracking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentTrackingRepo extends JpaRepository<ShipmentTracking, Integer> {
    ShipmentTracking findShipmentStatusByOrderId(String orderId);
}
