package com.harshith.ratelimiter.algorithm;

import com.harshith.ratelimiter.RateLimitResult;
import com.harshith.ratelimiter.RateLimiter;
import com.harshith.ratelimiter.RateLimiterConfig;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

import java.util.List;

public class TokenBucketLimiter implements RateLimiter {

    private final StringRedisTemplate redis;
    private final int capacity;
    private final int refillRatePerSecond;
    private final DefaultRedisScript<List> script;

    public TokenBucketLimiter(StringRedisTemplate redis, RateLimiterConfig config) {
        this.redis = redis;
        this.capacity = config.limit();
        this.refillRatePerSecond = config.windowSeconds();
        this.script = new DefaultRedisScript<>();
        this.script.setScriptSource(new ResourceScriptSource(
                new ClassPathResource("lua/token_bucket.lua")));
        this.script.setResultType(List.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public RateLimitResult tryAcquire(String key) {
        long now = System.currentTimeMillis();
        List<Long> result = (List<Long>) redis.execute(
                script,
                List.of("rl:tb:" + key),
                String.valueOf(capacity),
                String.valueOf(refillRatePerSecond),
                String.valueOf(now)
        );
        if (result == null || result.isEmpty()) return RateLimitResult.denied(1000L);
        boolean allowed = result.get(0) == 1L;
        long remaining = result.get(1);
        return allowed ? RateLimitResult.allowed(remaining) : RateLimitResult.denied(1000L / refillRatePerSecond);
    }

    @Override
    public RateLimitResult getStatus(String key) {
        return tryAcquire(key);
    }
}
