package com.LangChan4JLarning.agents;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface ProjectAIAgent {
    String chat(String message);

}
