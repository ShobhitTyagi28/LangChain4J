package com.LangChan4JLarning.tools;

import com.LangChan4JLarning.dto.RefundDecision;
import com.LangChan4JLarning.dto.RefundPolicyDTO;
import com.LangChan4JLarning.service.RefundService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RefundTool {
    @Autowired
    private RefundService refundService;

    @Tool("check whether an order is eligible for refund or not")
    public RefundDecision checkRefundStatus(String orderStatus) {
        System.out.println("Tool called checkRefundStatus with order status: "+orderStatus);

        RefundPolicyDTO policy = refundService.chekRefundStatus(orderStatus);
        return  new RefundDecision(
                policy.getEligible(),
                policy.getMessage()
        );
    }
}
