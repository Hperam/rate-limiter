package com.harshith.ratelimiter;

public interface RateLimiter {
    RateLimitResult tryAcquire(String key);
    RateLimitResult getStatus(String key);
}
