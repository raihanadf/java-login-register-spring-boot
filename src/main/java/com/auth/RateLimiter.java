package com.auth;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MILLIS = 15 * 60 * 1000L;

    private final ConcurrentHashMap<String, AttemptRecord> attempts = new ConcurrentHashMap<>();

    public void checkAndRecord(String ip) {
        AttemptRecord record = attempts.compute(ip, (key, existing) -> {
            long now = Instant.now().toEpochMilli();
            if (existing == null || now - existing.windowStart > WINDOW_MILLIS) {
                return new AttemptRecord(now, 1);
            }
            return new AttemptRecord(existing.windowStart, existing.count + 1);
        });

        if (record.count > MAX_ATTEMPTS) {
            throw new RateLimitException("Too many attempts. Try again later.");
        }
    }

    public void reset(String ip) {
        attempts.remove(ip);
    }

    private static class AttemptRecord {
        final long windowStart;
        final int count;

        AttemptRecord(long windowStart, int count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
