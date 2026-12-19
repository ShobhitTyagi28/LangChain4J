package com.LangChan4JLarning.config;

import com.LangChan4JLarning.agents.*;
import com.LangChan4JLarning.tools.OrderTool;
import com.LangChan4JLarning.tools.RefundTool;
import com.LangChan4JLarning.tools.ShippingTool;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.supervisor.SupervisorAgent;
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {
    @Bean
    OrderAgentForMultiAgents orderAgent(ChatModel chatModel, OrderTool orderTool) {
        return AgenticServices
                .agentBuilder(OrderAgentForMultiAgents.class)
                .chatModel(chatModel)
                .tools(orderTool)
                .outputKey("orderDetails")
                .build();
    }
    @Bean
    RefundAgent refundAgent(ChatModel chatModel, RefundTool refundTool){
        return AgenticServices
                .agentBuilder(RefundAgent.class)
                .chatModel(chatModel)
                .tools(refundTool)
                .outputKey("refundDecision")
                .build();

    }
    @Bean
    ResponseAgent responseAgent(ChatModel chatModel){
        return AgenticServices
                .agentBuilder(ResponseAgent.class)
                .chatModel(chatModel)
                .outputKey("finalResponse")
                .build();
    }
    @Bean
    ShippingAgent shippingAgent(ChatModel chatModel, ShippingTool shippingTool){
        return AgenticServices
                .agentBuilder(ShippingAgent.class)
                .chatModel(chatModel)
                .tools(shippingTool)
                .outputKey("shippingDetails")
                .build();
    }
// To achieve the dynamic calling of agents we use supervisor agent
    @Bean
    SupervisorAgent supervisorAgent(ChatModel chatModel, OrderAgentForMultiAgents orderAgent,
                              RefundAgent refundAgent, ResponseAgent responseAgent, ShippingAgent shippingAgent){
        return AgenticServices
                .supervisorBuilder(SupervisorAgent.class)
                .chatModel(chatModel)
                .subAgents(orderAgent, refundAgent, shippingAgent,responseAgent)
                .responseStrategy(SupervisorResponseStrategy.LAST)
                .build();
    }


//WorkflowSupportAgent will orchastrate all other agents and maintain the order of execution
    @Bean
    WorkflowSupportAgent workflowSupportAgent(OrderAgentForMultiAgents orderAgent,
                                              RefundAgent refundAgent, ResponseAgent responseAgent){
        return AgenticServices
                .sequenceBuilder(WorkflowSupportAgent.class)  //sequenceBuilder fixed the execution flow of agents
                .subAgents(orderAgent, refundAgent, responseAgent)
                .outputKey("finalResponse")
                .build();

    }

    }
