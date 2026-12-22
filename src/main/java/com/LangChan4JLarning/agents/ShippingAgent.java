package com.LangChan4JLarning.agents;

import com.LangChan4JLarning.dto.OrdersDto;
import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ShippingAgent {

    @UserMessage("""
        Check the order details for the following request:

        {{request}}
        Order Details: {{orderDetails}}
        Extract the order Id and use the shipping Tool to get urrent shipping status of the order.
        Return the shipping information clearly.
        """)
    @Agent(
            name = "ShippingAgent",
            outputKey = "shippingDetails",
            description = "This agent is responsible for checking the shipping status of orders." )
    String checkShipping(@V("request") String request,@V("orderDetails") OrdersDto orderDetails);

}
