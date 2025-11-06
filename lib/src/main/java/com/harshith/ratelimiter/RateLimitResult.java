package com.harshith.ratelimiter;

public record RateLimitResult(
        boolean allowed,
        long remaining,
        long resetAfterMs,
        long retryAfterMs
) {
    public static RateLimitResult allowed(long remaining) {
        return new RateLimitResult(true, remaining, 0, 0);
    }

    public static RateLimitResult denied(long retryAfterMs) {
        return new RateLimitResult(false, 0, 0, retryAfterMs);
    }
}
