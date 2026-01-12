package com.example.englishservice.service;

import com.example.englishservice.domain.chat.ChatHistoryItem;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatHistoryService {

    private static final Duration TTL = Duration.ofMinutes(5);
    private static final String KEY_PREFIX = "chat:history:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    private String keyForUser(Long userId) {
        return KEY_PREFIX + userId;
    }

    public List<ChatHistoryItem> getHistory(Long userId) {
        String key = keyForUser(userId);
        List<String> raw = redisTemplate.opsForList().range(key, 0, -1);
        if (raw == null || raw.isEmpty()) {
            return new ArrayList<>();
        }
        List<ChatHistoryItem> result = new ArrayList<>();
        for (String json : raw) {
            try {
                ChatHistoryItem item = objectMapper.readValue(json, ChatHistoryItem.class);
                result.add(item);
            } catch (Exception e) {
                log.warn("Failed to parse chat history item from redis: {}", e.getMessage());
            }
        }
        return result;
    }

    public void appendMessage(Long userId, ChatHistoryItem item) {
        String key = keyForUser(userId);
        try {
            String json = objectMapper.writeValueAsString(item);
            redisTemplate.opsForList().rightPush(key, json);
            redisTemplate.expire(key, TTL);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize chat history item: {}", e.getMessage());
        }
    }

    public void clearHistory(Long userId) {
        if (userId == null) return;
        String key = keyForUser(userId);
        redisTemplate.delete(key);
    }
}
