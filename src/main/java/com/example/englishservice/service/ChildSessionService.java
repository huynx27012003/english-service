package com.example.englishservice.service;

import com.example.englishservice.domain.model.ChildSession;
import com.example.englishservice.repository.ChildSessionRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChildSessionService {

    private static final String LAST_ACTIVE_KEY_PREFIX = "child:session:last_active:";
    private static final String CURRENT_SESSION_KEY_PREFIX = "child:session:current:";
    private static final Duration REDIS_TTL = Duration.ofDays(2);
    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Ho_Chi_Minh");

    private final ChildSessionRepo childSessionRepo;
    private final StringRedisTemplate redisTemplate;

    private String lastActiveKey(Long sessionId) {
        return LAST_ACTIVE_KEY_PREFIX + sessionId;
    }

    private String currentSessionKey(Long childId) {
        return CURRENT_SESSION_KEY_PREFIX + childId;
    }

    public ChildSession startSession(Long childId) {
        // Đóng các session cũ (nếu còn mở) của child này
        closeOpenSessionsForChild(childId);

        LocalDateTime now = LocalDateTime.now(ZONE_ID);
        ChildSession session = ChildSession.builder()
                .childId(childId)
                .startTime(now)
                .endTime(null)
                .durationSeconds(null)
                .build();
        session = childSessionRepo.save(session);

        String lastActiveKey = lastActiveKey(session.getMrid());
        redisTemplate.opsForValue().set(lastActiveKey, now.toString(), REDIS_TTL);
        redisTemplate.opsForValue().set(currentSessionKey(childId), String.valueOf(session.getMrid()), REDIS_TTL);

        log.info("Started study session id={} for childId={}", session.getMrid(), childId);
        return session;
    }

    public void heartbeat(Long sessionId) {
        if (sessionId == null) {
            return;
        }
        childSessionRepo.findById(sessionId).ifPresent(session -> {
            if (session.getEndTime() != null) {
                return;
            }
            LocalDateTime now = LocalDateTime.now(ZONE_ID);
            redisTemplate.opsForValue().set(lastActiveKey(sessionId), now.toString(), REDIS_TTL);
        });
    }

    public ChildSession endSession(Long sessionId) {
        if (sessionId == null) {
            throw new IllegalArgumentException("sessionId is required");
        }
        ChildSession session = childSessionRepo.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (session.getEndTime() != null) {
            return session;
        }

        LocalDateTime now = LocalDateTime.now(ZONE_ID);
        LocalDateTime lastActive = null;
        try {
            String lastActiveStr = redisTemplate.opsForValue().get(lastActiveKey(sessionId));
            if (lastActiveStr != null) {
                lastActive = LocalDateTime.parse(lastActiveStr);
            }
        } catch (Exception ex) {
            log.warn("Failed to parse last active time for session {}", sessionId, ex);
        }

        LocalDateTime endTime = lastActive != null && lastActive.isAfter(session.getStartTime())
                ? lastActive
                : now;

        session.setEndTime(endTime);
        long durationSeconds = Duration.between(session.getStartTime(), endTime).getSeconds();
        if (durationSeconds < 0) {
            durationSeconds = 0;
        }
        session.setDurationSeconds(durationSeconds);
        session = childSessionRepo.save(session);

        redisTemplate.delete(lastActiveKey(sessionId));
        redisTemplate.delete(currentSessionKey(session.getChildId()));

        log.info("Ended study session id={} for childId={}, durationSeconds={}",
                sessionId, session.getChildId(), durationSeconds);
        return session;
    }

    private void closeOpenSessionsForChild(Long childId) {
        if (childId == null) {
            return;
        }
        List<ChildSession> openSessions = childSessionRepo.findAll().stream()
                .filter(s -> childId.equals(s.getChildId()) && s.getEndTime() == null)
                .toList();
        for (ChildSession session : openSessions) {
            try {
                endSession(session.getMrid());
            } catch (Exception ex) {
                log.warn("Failed to close old session id={} for childId={}", session.getMrid(), childId, ex);
            }
        }
    }
}

