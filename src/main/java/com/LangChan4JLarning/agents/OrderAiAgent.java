package com.LangChan4JLarning.agents;

import dev.langchain4j.service.spring.AiService;

@AiService
public interface OrderAiAgent {  //this is order agent without Agentic Scope.this is used for understanding purpose only.
    public String chat(String message);
}
