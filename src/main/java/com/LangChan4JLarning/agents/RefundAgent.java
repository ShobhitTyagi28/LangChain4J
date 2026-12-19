package com.LangChan4JLarning.agents;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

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
            description = "This agent is responsible for handling refund-related tasks, including checking refund status."
    )
    public String checkRefund(@V("request") String request,@V("orderDetails") String orderDetails);

}
