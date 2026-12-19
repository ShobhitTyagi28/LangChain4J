package com.LangChan4JLarning.agents;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;


public interface ResponseAgent {
    @UserMessage("""
             You are a customer support response agent.
            
            User Request: {{request}}
            Order Details: {{orderDetails}}
            Shipping Details: {{shippingDetails}}
            Refund Decision: {{refundDecision}}

            Use the available information to answer the customer.
            If refund information is unavailable, do not assume
            that the customer is eligible or ineligible.

            Do not invent any information.
        """)
    @Agent(
            outputKey = "finalResponse",
            description = "Create final response."
    )
    public String checkResponse(@V("request") String request, @V("orderDetails") String orderDetails,
                                @V("shippingDetails") String shippingDetails, @V("refundDecision") String refundDecision);
}