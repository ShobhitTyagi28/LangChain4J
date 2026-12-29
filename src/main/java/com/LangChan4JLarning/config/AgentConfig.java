package com.LangChan4JLarning.config;

import com.LangChan4JLarning.agents.*;
import com.LangChan4JLarning.dto.OrdersDto;
import com.LangChan4JLarning.dto.RefundDecision;
import com.LangChan4JLarning.dto.RefundPolicyDTO;
import com.LangChan4JLarning.memory.RedisChatMemoryStore;
import com.LangChan4JLarning.service.ConversationContextResolver;
import com.LangChan4JLarning.service.OrderService;
import com.LangChan4JLarning.service.RefundService;
import com.LangChan4JLarning.tools.OrderTool;
import com.LangChan4JLarning.tools.RefundTool;
import com.LangChan4JLarning.tools.ShippingTool;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.scope.AgenticScope;
import dev.langchain4j.agentic.supervisor.SupervisorAgent;
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy;
import dev.langchain4j.agentic.workflow.HumanInTheLoop;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.BufferedReader;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.LangChan4JLarning.memory.RedisChatMemoryStore;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;

import org.springframework.beans.factory.annotation.Value;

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
    RefundAgent refundAgent(ChatModel chatModel, RefundTool refundTool) {
        return AgenticServices
                .agentBuilder(RefundAgent.class)
                .chatModel(chatModel)
                .tools(refundTool)
                .outputKey("refundDecision")
                .build();

    }

    @Bean
    ResponseAgent responseAgent(ChatModel chatModel) {
        return AgenticServices
                .agentBuilder(ResponseAgent.class)
                .chatModel(chatModel)
                .outputKey("finalResponse")
                .build();
    }

    @Bean
    ShippingAgent shippingAgent(ChatModel chatModel, ShippingTool shippingTool) {
        return AgenticServices
                .agentBuilder(ShippingAgent.class)
                .chatModel(chatModel)
                .tools(shippingTool)
                .outputKey("shippingDetails")
                .build();
    }

    @Bean
    public HumanInTheLoop refundApproval() {
        return AgenticServices.
                humanInTheLoopBuilder()
                .description("""
                                This agent authorizes actual refund execution.
                            
                                Invoke this agent ONLY when BOTH conditions are true:
                            
                                1. The customer explicitly requests execution of a refund.
                                2. refundDecision.eligibleForRefund is true.
                            
                                NEVER invoke this agent for:
                                - Refund eligibility enquiries.
                                - Refund policy enquiries.
                                - Order status enquiries.
                                - Shipping status enquiries.
                            
                                Questions such as "Am I eligible for a refund?"
                                are informational requests and do not authorize
                                refund execution.
                            
                                Refund eligibility alone is not sufficient
                                to request human approval.
                                """)
                .inputKeys(String.class, "request", OrdersDto.class, "orderDetails", RefundDecision.class, "refundDecision")
                .outputKey("humanApproval")
                .responseProvider(scope -> {
                    RefundDecision refundDecision = scope.readState("refundDecision",
                            new RefundDecision(false, ""));
                    if (!Boolean.TRUE.equals(refundDecision.eligibleForRefund())) {
                        return "Refund is not eligible. Approval is not required.";
                    }

                    try {
                        BufferedReader reader = new BufferedReader(new java.io.InputStreamReader(System.in));
                        System.out.println("Approve refund? Enter APPROVE or REJECT:");

                        String approval = reader.readLine();
                        if (approval == null) {
                            return "REJECT";
                        }
                        return "APPROVE".equalsIgnoreCase(approval) ? "APPROVE" : "REJECT";
                    } catch (Exception e) {
                        return "Error reading human approval: " + e.getMessage();
                    }
                })
                .build();
    }

    @Bean
    public AgenticServices.AgenticScopeFunction<String> executeRefund(
            RefundService refundService) {

        return AgenticServices.nonAiAgentBuilder(agenticScope -> {

                    String request =
                            agenticScope.readState("request", "");

                    RefundDecision refundDecision =
                            agenticScope.readState(
                                    "refundDecision",
                                    new RefundDecision(false, "")
                            );

                    String approval =
                            agenticScope.readState("humanApproval", "");

                    OrdersDto orderDetails =
                            agenticScope.readState(
                                    "orderDetails", new OrdersDto()
                            );

                    String orderId = orderDetails.getOrderId();

                    if (orderId == null || orderId.isBlank()) {
                        return "Refund cannot be processed. Order ID is missing.";
                    }

                    // Demo safeguard: require explicit execution request
                    String expectedRequest =
                            "Please process my refund for order " + orderId;

                    if (!expectedRequest.equalsIgnoreCase(request.trim())) {
                        return "No explicit refund execution request.";
                    }

                    // Check refund eligibility
                    if (!refundDecision.eligibleForRefund()) {
                        return "Refund cannot be processed. Order is not eligible.";
                    }

                    // Check human approval
                    if (!"APPROVE".equalsIgnoreCase(approval)) {
                        return "Refund not approved. No refund processed.";
                    }

                    System.out.println(
                            "Executing refund for order: " + orderId
                    );

                    return refundService.processRefund(orderId);

                })
                .description("""
        Executes the refund for an order.

        Invoke this agent ONLY when:
        1. Customer explicitly requests refund execution.
        2. Refund eligibility is confirmed.
        3. Human approval is APPROVE.

        Never execute for refund eligibility enquiries.
        Never execute if human approval is missing or REJECT.

        Returns the actual refund execution result.
        """)
                .inputKeys(
                        String.class, "request",
                        OrdersDto.class, "orderDetails",
                        RefundDecision.class, "refundDecision",
                        String.class, "humanApproval"
                )
                .outputKey("refundExecutionStatus")
                .build();
    }

    @Bean
    public AgenticServices.AgenticScopeFunction<OrdersDto>
    nonAiOrderAgent(OrderService orderService) {

        return AgenticServices.nonAiAgentBuilder(scope -> {

                    String request = scope.readState("request", "");

                    Pattern pattern = Pattern.compile(
                            "\\bORD\\d+\\b",
                            Pattern.CASE_INSENSITIVE
                    );

                    Matcher matcher = pattern.matcher(request);

                    if (!matcher.find()) {
                        throw new IllegalArgumentException(
                                "Order ID is missing"
                        );
                    }

                    String orderId = matcher.group()
                            .toUpperCase(Locale.ROOT);

                    System.out.println(
                            "Non-AI OrderAgent called: " + orderId
                    );

                    return orderService.getOrderStatus(orderId);

                })
                .description("""
                    Retrieves order details from the database.
                
                    Invoke this agent before checking refund eligibility,
                    shipping status or requesting refund approval.
                
                    Returns complete order details including order ID,
                    order status and payment status.
                    """)
                .inputKey(String.class, "request")
                .outputKey("orderDetails")
                .build();
    }
    // To achieve the dynamic calling of agents we use supervisor agent
//    @Bean
//    SupervisorAgent supervisorAgent(ChatModel chatModel, OrderAgentForMultiAgents orderAgent,
//                                    RefundAgent refundAgent, ResponseAgent responseAgent, ShippingAgent shippingAgent,
//                                    HumanInTheLoop refundApproval, AgenticServices.AgenticScopeFunction<String> executeRefund) {
//        return AgenticServices
//                .supervisorBuilder(SupervisorAgent.class)
//                .chatModel(chatModel)
//                .subAgents(orderAgent, refundAgent, shippingAgent, refundApproval, executeRefund, responseAgent)
//                .responseStrategy(SupervisorResponseStrategy.LAST)
//                .build();
//    }

    @Bean
    SupervisorAgent supervisorAgent(

            ChatModel chatModel,

            @Qualifier("nonAiOrderAgent")
            AgenticServices.AgenticScopeFunction<OrdersDto>
                    nonAiOrderAgent,

            @Qualifier("nonAiRefundAgent")
            AgenticServices.AgenticScopeFunction<RefundDecision>
                    nonAiRefundAgent,

            ShippingAgent shippingAgent,
            ResponseAgent responseAgent,
            HumanInTheLoop refundApproval,
            AgenticServices.AgenticScopeFunction<String>
                    executeRefund) {

        return AgenticServices
                .supervisorBuilder(SupervisorAgent.class)
                .chatModel(chatModel)
                .subAgents(
                        nonAiOrderAgent,
                        nonAiRefundAgent,
                        shippingAgent,
                        refundApproval,
                        executeRefund,
                        responseAgent
                )
                .responseStrategy(
                        SupervisorResponseStrategy.LAST
                )
                .build();
    }


    //WorkflowSupportAgent will orchastrate all other agents and maintain the order of execution
    @Bean
    WorkflowSupportAgent workflowSupportAgent(OrderAgentForMultiAgents orderAgent,
                                              RefundAgent refundAgent, ResponseAgent responseAgent) {
        return AgenticServices
                .sequenceBuilder(WorkflowSupportAgent.class)  //sequenceBuilder fixed the execution flow of agents
                .subAgents(orderAgent, refundAgent, responseAgent)
                .outputKey("finalResponse")
                .build();

    }

    @Bean
    public AgenticServices.AgenticScopeFunction<RefundDecision>
    nonAiRefundAgent(RefundTool refundTool) {

        return AgenticServices.nonAiAgentBuilder(scope -> {

                    OrdersDto orderDetails = scope.readState(
                            "orderDetails", new OrdersDto()
                    );

                    if (orderDetails.getOrderId() == null ||
                            orderDetails.getStatus() == null) {

                        throw new IllegalStateException(
                                "Order details are missing. " +
                                        "OrderAgent must execute first."
                        );
                    }

                    System.out.println(
                            "Non-AI RefundAgent called for order: "
                                    + orderDetails.getOrderId()
                    );

                    System.out.println(
                            "Order status: " + orderDetails.getStatus()
                    );

                    RefundDecision decision =
                            refundTool.checkRefundStatus(
                                    orderDetails.getStatus()
                            );

                    System.out.println("Refund decision: " + decision);

                    return decision;

                })
                .description("""
                    Checks refund eligibility using the refund policy
                    stored in the database.
            
                    Requires orderDetails from the Non-AI OrderAgent.
            
                    Only checks eligibility.
                    Does not authorize or execute refunds.
                    """)
                .inputKey(OrdersDto.class, "orderDetails")
                .outputKey("refundDecision")
                .build();
    }

    @Bean
    public ChatMemoryProvider chatMemoryProvider(RedisChatMemoryStore redisChatMemoryStore,@Value("${app.ai.memory.max-messages:20}")
            int maxMessages) {

        return memoryId ->
                MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(maxMessages)
                        .chatMemoryStore(redisChatMemoryStore)
                        .build();
    }

    @Bean
    ConversationContextResolver conversationContextResolver(
            ChatModel chatModel) {

        return AiServices
                .builder(ConversationContextResolver.class)
                .chatModel(chatModel)
                .build();
    }
}