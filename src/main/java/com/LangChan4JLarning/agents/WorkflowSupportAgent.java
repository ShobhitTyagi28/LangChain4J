package com.LangChan4JLarning.agents;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

public interface WorkflowSupportAgent {
    //WorkflowSupportAgent will orcastrate all other agents and maintain the order of execution
    @Agent
    String handle(@V("request") String request);
}
