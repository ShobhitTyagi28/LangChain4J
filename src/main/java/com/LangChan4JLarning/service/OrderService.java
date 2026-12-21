package com.LangChan4JLarning.service;

import com.LangChan4JLarning.dto.OrdersDto;
import org.springframework.stereotype.Service;


public interface OrderService {
    public OrdersDto getOrderStatus(String id);;
    public OrdersDto cancelOrder(String id);
}
