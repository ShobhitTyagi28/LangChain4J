package com.LangChan4JLarning.tools;

import com.LangChan4JLarning.dto.RefundPolicyDTO;
import com.LangChan4JLarning.dto.ShipmentTrackingDTO;
import com.LangChan4JLarning.service.ShipmentTrackingService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ShippingTool {
    @Autowired
    private ShipmentTrackingService shipmentTrackingService;

    @Tool("check the shipping status of an order by its order ID")
    public ShipmentTrackingDTO checkShippingStatus(String orderId) {
        System.out.println("Tool called checkShippingStatus with order id: "+orderId);
        return shipmentTrackingService.getTracking(orderId);
    }
}
