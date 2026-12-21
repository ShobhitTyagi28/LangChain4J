package com.LangChan4JLarning.service;

import com.LangChan4JLarning.dao.Orders;
import com.LangChan4JLarning.dao.RefundPolicy;
import com.LangChan4JLarning.dto.RefundPolicyDTO;
import com.LangChan4JLarning.repository.OrdersRepository;
import com.LangChan4JLarning.repository.RefundPolicyRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RefundService {
    @Autowired
    private RefundPolicyRepo refundPolicyRepo;

    @Autowired
    private OrdersRepository orderRepository;

    public RefundPolicyDTO chekRefundStatus(String orderStatus) {
        RefundPolicy refundPolicy = refundPolicyRepo.findRefundStatusByOrderStatus(orderStatus);
        if (refundPolicy != null) {
            RefundPolicyDTO refundPolicyDTO = new RefundPolicyDTO();
            refundPolicyDTO.setOrderStatus(refundPolicy.getOrderStatus());
            refundPolicyDTO.setEligible(refundPolicy.getEligible());
            refundPolicyDTO.setMessage(refundPolicy.getMessage());
            return refundPolicyDTO;
        } else {
            throw new IllegalArgumentException("No refund policy found for order status: " + orderStatus);
        }


    }
    public String processRefund(String orderId){
         Orders orders
                 = orderRepository.findByOrderId(orderId);
         if("REFUNDED".equals(orders.getPaymentStatus())){
             return "Refund already processed for order ID: " + orderId;

         }
         orders.setPaymentStatus("REFUNDED");
         orders.setStatus("CANCELLED");
         orders.setExpectedDelivery(null);
         orderRepository.save(orders);
        return "Refund processed for order ID: " + orderId;
    }
}
