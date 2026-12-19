package com.LangChan4JLarning.service;

import com.LangChan4JLarning.dao.Orders;
import com.LangChan4JLarning.dto.OrdersDto;
import com.LangChan4JLarning.repository.OrdersRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl implements OrderService{
     private OrdersRepository ordersRepository;
     public OrderServiceImpl(OrdersRepository ordersRepository){
         this.ordersRepository =ordersRepository;
     }

     public OrdersDto getOrderStatus(String id){
         Orders orders = ordersRepository.findByOrderId(id);
         return toDto(orders);
     }

     public OrdersDto cancelOrder(String id){
         Orders orders = ordersRepository.findByOrderId(id);
         if(orders.getStatus().equalsIgnoreCase("SHIPPED")){
                throw new IllegalStateException("Cannot cancel order that has already been shipped.");
            } else {
                orders.setStatus("CANCELLED");
                orders.setExpectedDelivery(null);
                ordersRepository.save(orders);
                return toDto(orders);
         }
     }

    public  OrdersDto toDto(Orders entity) {
        OrdersDto dto = new OrdersDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public  Orders toEntity(OrdersDto dto) {
        Orders entity = new Orders();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }
}

