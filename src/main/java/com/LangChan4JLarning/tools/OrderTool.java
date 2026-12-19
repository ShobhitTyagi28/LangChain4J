package com.LangChan4JLarning.tools;

import com.LangChan4JLarning.dao.Orders;
import com.LangChan4JLarning.dto.OrdersDto;
import com.LangChan4JLarning.service.OrderService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderTool {

    private OrderService orderService;
    public OrderTool(OrderService orderService){
        this.orderService = orderService;
    }

    @Tool(
             "Get the status of an order by its ID. Returns the order status, expected delivery date, and other relevant information."
    )
    public OrdersDto getOrderStatus(String orderId){
        System.out.println("Tool called getOrderStatus with order id: "+orderId);
        return orderService.getOrderStatus(orderId);
    }
    @Tool("Cancel an order")
    public OrdersDto cancelOrder(String orderId){
        System.out.println("Tool called cancelOrder with order id: "+orderId);
        return orderService.cancelOrder(orderId);
    }

}
