package com.LangChan4JLarning.agents;
import com.LangChan4JLarning.dto.OrdersDto;
import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface OrderAgentForMultiAgents {
    @UserMessage("""
        Check the order details for the following request:

        {{request}}

        Identify the order ID, order status and other relevant details.
        Return the order information clearly.
        """)
    @Agent(
            outputKey = "orderDetails",
            description = "This agent is responsible for handling order-related tasks, including checking order status and canceling orders."
    )
    OrdersDto checkOrder(@V("request") String request);


}
