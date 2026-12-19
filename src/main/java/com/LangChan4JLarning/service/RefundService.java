package com.LangChan4JLarning.service;

import com.LangChan4JLarning.dao.RefundPolicy;
import com.LangChan4JLarning.dto.RefundPolicyDTO;
import com.LangChan4JLarning.repository.RefundPolicyRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RefundService {
    @Autowired
    private RefundPolicyRepo refundPolicyRepo;

    public RefundPolicyDTO chekRefundStatus(String orderStatus) {
        RefundPolicy refundPolicy = refundPolicyRepo.findRefundStatusByOrderStatus(orderStatus);
        if (refundPolicy != null) {
            RefundPolicyDTO refundPolicyDTO = new RefundPolicyDTO();
            refundPolicyDTO.setOrderStatus(refundPolicy.getOrderStatus());
            return refundPolicyDTO;
        } else {
            throw new IllegalArgumentException("No refund policy found for order status: " + orderStatus);
        }
    }
}
