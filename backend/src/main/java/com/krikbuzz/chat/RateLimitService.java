package com.krikbuzz.chat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class RateLimitService {

    private static final int RATE_LIMIT_MESSAGES = 5;
    private static final int RATE_LIMIT_WINDOW_SECONDS = 10;
    private static final long RATE_LIMIT_WINDOW_MS = RATE_LIMIT_WINDOW_SECONDS * 1000L;

    private final RedisTemplate<String, String> redisTemplate;
    // In-memory sliding-window fallback when Redis is disabled or unavailable
    private final ConcurrentHashMap<UUID, Deque<Long>> localWindows = new ConcurrentHashMap<>();

    @Value("${app.redis.enabled:false}")
    private boolean redisEnabled;

    public RateLimitService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isAllowed(UUID userId) {
        if (!redisEnabled) {
            return isAllowedLocally(userId);
        }
        String key = "chat:rl:" + userId;
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (Long.valueOf(1L).equals(count)) {
                redisTemplate.expire(key, RATE_LIMIT_WINDOW_SECONDS, TimeUnit.SECONDS);
            }
            return count != null && count <= RATE_LIMIT_MESSAGES;
        } catch (Exception e) {
            return isAllowedLocally(userId);
        }
    }

    private boolean isAllowedLocally(UUID userId) {
        long now = System.currentTimeMillis();
        Deque<Long> window = localWindows.computeIfAbsent(userId, k -> new ArrayDeque<>());
        synchronized (window) {
            while (!window.isEmpty() && now - window.peekFirst() >= RATE_LIMIT_WINDOW_MS) {
                window.pollFirst();
            }
            if (window.size() >= RATE_LIMIT_MESSAGES) {
                return false;
            }
            window.addLast(now);
            return true;
        }
    }

    public long getRemainingMessages(UUID userId) {
        if (!redisEnabled) {
            return getRemainingMessagesLocally(userId);
        }
        String key = "chat:rl:" + userId;
        try {
            Object count = redisTemplate.opsForValue().get(key);
            if (count == null) {
                return RATE_LIMIT_MESSAGES;
            }
            long current = Long.parseLong((String) count);
            return Math.max(0, RATE_LIMIT_MESSAGES - current);
        } catch (Exception e) {
            return getRemainingMessagesLocally(userId);
        }
    }

    private long getRemainingMessagesLocally(UUID userId) {
        Deque<Long> window = localWindows.get(userId);
        if (window == null) return RATE_LIMIT_MESSAGES;
        long now = System.currentTimeMillis();
        synchronized (window) {
            while (!window.isEmpty() && now - window.peekFirst() >= RATE_LIMIT_WINDOW_MS) {
                window.pollFirst();
            }
            return Math.max(0, RATE_LIMIT_MESSAGES - window.size());
        }
    }
}
