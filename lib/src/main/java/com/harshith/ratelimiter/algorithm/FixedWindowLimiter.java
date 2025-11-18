package com.harshith.ratelimiter.algorithm;

import com.harshith.ratelimiter.RateLimitResult;
import com.harshith.ratelimiter.RateLimiter;
import com.harshith.ratelimiter.RateLimiterConfig;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

import java.util.List;

public class FixedWindowLimiter implements RateLimiter {

    private final StringRedisTemplate redis;
    private final int limit;
    private final int windowSeconds;
    private final DefaultRedisScript<List> script;

    public FixedWindowLimiter(StringRedisTemplate redis, RateLimiterConfig config) {
        this.redis = redis;
        this.limit = config.limit();
        this.windowSeconds = config.windowSeconds();
        this.script = new DefaultRedisScript<>();
        this.script.setScriptSource(new ResourceScriptSource(
                new ClassPathResource("lua/fixed_window.lua")));
        this.script.setResultType(List.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public RateLimitResult tryAcquire(String key) {
        List<Long> result = (List<Long>) redis.execute(
                script,
                List.of("rl:fw:" + key),
                String.valueOf(limit),
                String.valueOf(windowSeconds)
        );
        if (result == null || result.isEmpty()) return RateLimitResult.denied(windowSeconds * 1000L);
        boolean allowed = result.get(0) == 1L;
        long remaining = result.get(1);
        return allowed ? RateLimitResult.allowed(remaining) : RateLimitResult.denied(windowSeconds * 1000L);
    }

    @Override
    public RateLimitResult getStatus(String key) {
        return tryAcquire(key);
    }
}
