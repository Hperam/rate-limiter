package com.harshith.ratelimiter;

import com.harshith.ratelimiter.algorithm.FixedWindowLimiter;
import com.harshith.ratelimiter.algorithm.SlidingWindowLimiter;
import com.harshith.ratelimiter.algorithm.TokenBucketLimiter;
import org.springframework.data.redis.core.StringRedisTemplate;

public class RedisRateLimiterFactory {

    private final StringRedisTemplate redis;

    public RedisRateLimiterFactory(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public RateLimiter create(RateLimiterConfig config) {
        return switch (config.algorithm()) {
            case TOKEN_BUCKET -> new TokenBucketLimiter(redis, config);
            case SLIDING_WINDOW -> new SlidingWindowLimiter(redis, config);
            case FIXED_WINDOW -> new FixedWindowLimiter(redis, config);
        };
    }
}
