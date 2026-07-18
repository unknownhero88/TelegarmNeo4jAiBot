package com.example.telegram_ai_assistant.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitConfig {
    private final Map<Long, Bucket> cache = new ConcurrentHashMap<>();

    @Value("${bot.settings.rate-limit.tokens}")
    private int tokens;

    @Value("${bot.settings.rate-limit.duration-minutes}")
    private int durationMinutes;

    public Bucket resolveBucket(Long userId) {
        return cache.computeIfAbsent(userId, k -> Bucket.builder()
                .addLimit(Bandwidth.classic(tokens, Refill.intervally(tokens, Duration.ofMinutes(durationMinutes))))
                .build());
    }
}
