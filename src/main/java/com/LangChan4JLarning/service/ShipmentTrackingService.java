package com.LangChan4JLarning.service;

import com.LangChan4JLarning.dao.ShipmentTracking;
import com.LangChan4JLarning.dto.ShipmentTrackingDTO;
import com.LangChan4JLarning.repository.ShipmentTrackingRepo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ShipmentTrackingService {
    @Autowired
    private ShipmentTrackingRepo shipmentTrackingRepo;

    public ShipmentTrackingDTO getTracking(String orderId) {
        ShipmentTracking shipmentTracking = shipmentTrackingRepo.findShipmentStatusByOrderId(orderId);
        ShipmentTrackingDTO shipmentTrackingDTO = new ShipmentTrackingDTO();
        BeanUtils.copyProperties(shipmentTracking, shipmentTrackingDTO);
        return shipmentTrackingDTO;
    }

}
