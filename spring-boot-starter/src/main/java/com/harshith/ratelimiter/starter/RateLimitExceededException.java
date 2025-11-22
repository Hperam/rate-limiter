package com.harshith.ratelimiter.starter;

public class RateLimitExceededException extends RuntimeException {
    private final long retryAfterMs;

    public RateLimitExceededException(String key, long retryAfterMs) {
        super("Rate limit exceeded for key: " + key);
        this.retryAfterMs = retryAfterMs;
    }

    public long getRetryAfterMs() {
        return retryAfterMs;
    }
}
