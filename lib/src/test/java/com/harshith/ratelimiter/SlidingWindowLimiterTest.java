package com.harshith.ratelimiter;

import com.harshith.ratelimiter.algorithm.SlidingWindowLimiter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class SlidingWindowLimiterTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    static SlidingWindowLimiter limiter;

    @BeforeAll
    static void setup() {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(redis.getHost(), redis.getFirstMappedPort());
        factory.afterPropertiesSet();
        StringRedisTemplate template = new StringRedisTemplate(factory);
        template.afterPropertiesSet();
        limiter = new SlidingWindowLimiter(template, RateLimiterConfig.slidingWindow(5, 60));
    }

    @Test
    void allowsUpToLimit() {
        String key = "sw-allow-" + System.nanoTime();
        for (int i = 0; i < 5; i++) {
            assertThat(limiter.tryAcquire(key).allowed()).isTrue();
        }
    }

    @Test
    void deniesWhenLimitReached() {
        String key = "sw-deny-" + System.nanoTime();
        for (int i = 0; i < 5; i++) limiter.tryAcquire(key);
        assertThat(limiter.tryAcquire(key).allowed()).isFalse();
    }

    @Test
    void retryAfterIsPositiveWhenDenied() {
        String key = "sw-retry-" + System.nanoTime();
        for (int i = 0; i < 5; i++) limiter.tryAcquire(key);
        RateLimitResult result = limiter.tryAcquire(key);
        assertThat(result.retryAfterMs()).isPositive();
    }
}
