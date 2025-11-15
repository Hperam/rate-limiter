package com.harshith.ratelimiter.algorithm;

import com.harshith.ratelimiter.RateLimitResult;
import com.harshith.ratelimiter.RateLimiter;
import com.harshith.ratelimiter.RateLimiterConfig;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

import java.util.List;
import java.util.UUID;

public class SlidingWindowLimiter implements RateLimiter {

    private final StringRedisTemplate redis;
    private final int limit;
    private final long windowMs;
    private final DefaultRedisScript<List> script;

    public SlidingWindowLimiter(StringRedisTemplate redis, RateLimiterConfig config) {
        this.redis = redis;
        this.limit = config.limit();
        this.windowMs = config.windowSeconds() * 1000L;
        this.script = new DefaultRedisScript<>();
        this.script.setScriptSource(new ResourceScriptSource(
                new ClassPathResource("lua/sliding_window.lua")));
        this.script.setResultType(List.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public RateLimitResult tryAcquire(String key) {
        long now = System.currentTimeMillis();
        String reqId = UUID.randomUUID().toString();
        List<Long> result = (List<Long>) redis.execute(
                script,
                List.of("rl:sw:" + key),
                String.valueOf(limit),
                String.valueOf(windowMs),
                String.valueOf(now),
                reqId
        );
        if (result == null || result.isEmpty()) return RateLimitResult.denied(windowMs);
        boolean allowed = result.get(0) == 1L;
        long remaining = result.get(1);
        return allowed ? RateLimitResult.allowed(remaining) : RateLimitResult.denied(windowMs);
    }

    @Override
    public RateLimitResult getStatus(String key) {
        return tryAcquire(key);
    }
}
