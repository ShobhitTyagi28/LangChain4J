package com.LangChan4JLarning.controller;

import com.LangChan4JLarning.agents.OrderAgentForMultiAgents;
import com.LangChan4JLarning.agents.OrderAiAgent;
import com.LangChan4JLarning.agents.ProjectAIAgent;
import com.LangChan4JLarning.agents.WorkflowSupportAgent;
import com.LangChan4JLarning.dto.OrdersDto;
import com.LangChan4JLarning.service.SupervisorConversationService;
import dev.langchain4j.agentic.supervisor.SupervisorAgent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai-support")
public class AiSupportedController {
    @Autowired
    private OrderAiAgent orderAiAgent;
    @Autowired
    private WorkflowSupportAgent workflowSupportAgent;
    @Autowired
    private OrderAgentForMultiAgents orderAgent;
    @Autowired
    private SupervisorConversationService supervisorConversationService;;

    private ProjectAIAgent projectAIAgent;;
    public AiSupportedController(ProjectAIAgent projectAIAgent) {
        this.projectAIAgent = projectAIAgent;
    }
    @Autowired
    private SupervisorAgent supervisorAgent;
    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        return projectAIAgent.chat(message);

    }

    @GetMapping("/order")
    public String ordersupportedchat(@RequestParam String message) {
        return orderAiAgent.chat(message);

    }
    @GetMapping("/workflow")
    public String workflowSupport(@RequestParam String request){
        return workflowSupportAgent.handle(request);
    }

//    @GetMapping("/supervisor")
//    public String supervisorSupport(@RequestParam String request){
//        return supervisorAgent.invoke(request);
//    }

    @GetMapping("/supervisor")
    public String supervisorSupport(@RequestParam String conversationId,@RequestParam String request) {
        return supervisorConversationService.chat(conversationId,request);
    }

}
