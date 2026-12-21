package com.LangChan4JLarning.agents;

import com.LangChan4JLarning.dto.OrdersDto;
import com.LangChan4JLarning.dto.RefundDecision;
import com.LangChan4JLarning.dto.RefundPolicyDTO;
import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface RefundAgent {
    @UserMessage("""
        You are a Refund Support Agent.

        User Request: {{request}}

        Order Details: {{orderDetails}}

        Based on the order details and the refund policy,
        check whether the customer is eligible for a refund.

        Use the available refund tools to verify refund eligibility.
        Return a clear refund decision with an explanation.
        """)
    @Agent(
            outputKey = "refundDecision",
            description = """
        Checks whether an order is eligible for a refund
        using the refund policy.

        This agent only determines refund eligibility.

        It does not authorize or execute refunds.

        For refund eligibility enquiries, return the
        eligibility decision without requesting
        human approval.
        """
    )
    public RefundDecision checkRefund(@V("request") String request, @V("orderDetails") OrdersDto orderDetails);

}
