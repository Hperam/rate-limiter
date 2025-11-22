package com.harshith.ratelimiter.starter;

import com.harshith.ratelimiter.RateLimiterConfig.Algorithm;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    int limit() default 100;
    int windowSeconds() default 60;
    String key() default "#root.methodName";
    Algorithm algorithm() default Algorithm.SLIDING_WINDOW;
}
