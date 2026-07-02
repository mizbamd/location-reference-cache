package io.reference.location.cache;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class StampedeGuard {

    private final StringRedisTemplate redis;

    public StampedeGuard(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public boolean tryAcquire(String lockKey, Duration lockTtl) {
        Boolean acquired = redis.opsForValue().setIfAbsent(lockKey, "1", lockTtl);
        return Boolean.TRUE.equals(acquired);
    }

    public void release(String lockKey) {
        redis.delete(lockKey);
    }

    public Duration jitteredTtl(Duration base) {
        long jitterSeconds = ThreadLocalRandom.current().nextLong(0, 120);
        return base.plusSeconds(jitterSeconds);
    }
}
