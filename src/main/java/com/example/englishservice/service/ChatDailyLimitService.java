package com.example.englishservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatDailyLimitService {

    private static final String KEY_PREFIX = "chat:daily-count:";
    private static final int DAILY_LIMIT = 10;
    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Ho_Chi_Minh");

    private final StringRedisTemplate redisTemplate;

    private String keyFor(Long userId) {
        LocalDate today = LocalDate.now(ZONE_ID);
        return KEY_PREFIX + userId + ":" + today;
    }

    public long incrementAndGet(Long userId) {
        if (userId == null) {
            return Long.MAX_VALUE;
        }
        String key = keyFor(userId);
        Long current = redisTemplate.opsForValue().increment(key);
        if (current != null && current == 1L) {
            ZonedDateTime now = ZonedDateTime.now(ZONE_ID);
            ZonedDateTime endOfDay = now.toLocalDate().plusDays(1).atStartOfDay(ZONE_ID);
            Duration ttl = Duration.between(now, endOfDay);
            redisTemplate.expire(key, ttl);
        }
        return current != null ? current : 0L;
    }

    public boolean isOverLimit(long currentCount) {
        return currentCount > DAILY_LIMIT;
    }
}

