package com.LangChan4JLarning.service;

import org.springframework.stereotype.Service;
import dev.langchain4j.agentic.supervisor.SupervisorAgent;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.message.ChatMessageSerializer;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;

@Service
public class SupervisorConversationService {
    //This is where we connect your existing supervisor with Redis.
    private final SupervisorAgent supervisorAgent;

    private final ChatMemoryProvider chatMemoryProvider;

    private final ConversationContextResolver contextResolver;

    public SupervisorConversationService(
            SupervisorAgent supervisorAgent,
            ChatMemoryProvider chatMemoryProvider,
            ConversationContextResolver contextResolver) {

        this.supervisorAgent = supervisorAgent;
        this.chatMemoryProvider = chatMemoryProvider;
        this.contextResolver = contextResolver;
    }

    public String chat(String conversationId,String request) {

        // STEP 1: Get memory from Redis
        ChatMemory memory =
                chatMemoryProvider.get(conversationId);

        String contextualizedRequest = request;

        // STEP 2: Resolve context from previous messages
        if (!memory.messages().isEmpty()) {

            String history =
                    ChatMessageSerializer.messagesToJson(
                            memory.messages()
                    );

            contextualizedRequest =
                    contextResolver.resolve(history, request);
        }

        // STEP 3: Save original customer request
        memory.add(UserMessage.from(request));

        // STEP 4: Invoke your EXISTING supervisor
        String response =
                supervisorAgent.invoke(contextualizedRequest);

        // STEP 5: Save supervisor response in Redis
        memory.add(AiMessage.from(response));

        // STEP 6: Return response to customer
        return response;
    }
}
