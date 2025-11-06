package com.harshith.ratelimiter;

public record RateLimiterConfig(int limit, int windowSeconds, Algorithm algorithm) {

    public enum Algorithm {
        TOKEN_BUCKET,
        SLIDING_WINDOW,
        FIXED_WINDOW
    }

    public static RateLimiterConfig slidingWindow(int limit, int windowSeconds) {
        return new RateLimiterConfig(limit, windowSeconds, Algorithm.SLIDING_WINDOW);
    }

    public static RateLimiterConfig tokenBucket(int capacity, int refillRatePerSecond) {
        return new RateLimiterConfig(capacity, refillRatePerSecond, Algorithm.TOKEN_BUCKET);
    }

    public static RateLimiterConfig fixedWindow(int limit, int windowSeconds) {
        return new RateLimiterConfig(limit, windowSeconds, Algorithm.FIXED_WINDOW);
    }
}
