package com.LangChan4JLarning.memory;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component
public class RedisChatMemoryStore implements ChatMemoryStore {
//This class is responsible only for communicating with Redis.
    private final StringRedisTemplate redisTemplate;

    @Value("${app.ai.memory.ttl:24h}")
    private Duration ttl;

    @Value("${app.ai.memory.key-prefix}")
    private String keyPrefix;

    public RedisChatMemoryStore(
            StringRedisTemplate redisTemplate) {

        this.redisTemplate = redisTemplate;
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {

        String json = redisTemplate.opsForValue()
                .get(generateKey(memoryId));

        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }

        return new ArrayList<>(
                ChatMessageDeserializer.messagesFromJson(json)
        );
    }

    @Override
    public void updateMessages(
            Object memoryId,
            List<ChatMessage> messages) {

        String json =
                ChatMessageSerializer.messagesToJson(messages);

        redisTemplate.opsForValue()
                .set(generateKey(memoryId), json, ttl);
    }

    @Override
    public void deleteMessages(Object memoryId) {

        redisTemplate.delete(generateKey(memoryId));
    }

    private String generateKey(Object memoryId) {

        return keyPrefix + memoryId;
    }
}