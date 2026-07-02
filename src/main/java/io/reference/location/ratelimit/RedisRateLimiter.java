package io.reference.location.ratelimit;

import io.reference.location.cache.RedisKeySchema;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class RedisRateLimiter {

    private final StringRedisTemplate redis;
    private final long limitPerMinute;

    public RedisRateLimiter(
            StringRedisTemplate redis,
            @org.springframework.beans.factory.annotation.Value("${location.rate-limit.per-minute:120}") long limitPerMinute) {
        this.redis = redis;
        this.limitPerMinute = limitPerMinute;
    }

    public boolean allow(String clientId) {
        long minuteBucket = Instant.now().getEpochSecond() / 60;
        String key = RedisKeySchema.rateLimitKey(clientId, minuteBucket);
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redis.expire(key, java.time.Duration.ofMinutes(2));
        }
        return count != null && count <= limitPerMinute;
    }
}
