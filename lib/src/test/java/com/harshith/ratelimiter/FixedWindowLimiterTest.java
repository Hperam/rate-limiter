package com.harshith.ratelimiter;

import com.harshith.ratelimiter.algorithm.FixedWindowLimiter;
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
class FixedWindowLimiterTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    static FixedWindowLimiter limiter;

    @BeforeAll
    static void setup() {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(redis.getHost(), redis.getFirstMappedPort());
        factory.afterPropertiesSet();
        StringRedisTemplate template = new StringRedisTemplate(factory);
        template.afterPropertiesSet();
        limiter = new FixedWindowLimiter(template, RateLimiterConfig.fixedWindow(3, 60));
    }

    @Test
    void allowsExactLimit() {
        String key = "fw-test-" + System.nanoTime();
        assertThat(limiter.tryAcquire(key).allowed()).isTrue();
        assertThat(limiter.tryAcquire(key).allowed()).isTrue();
        assertThat(limiter.tryAcquire(key).allowed()).isTrue();
    }

    @Test
    void deniesAfterLimit() {
        String key = "fw-deny-" + System.nanoTime();
        limiter.tryAcquire(key);
        limiter.tryAcquire(key);
        limiter.tryAcquire(key);
        assertThat(limiter.tryAcquire(key).allowed()).isFalse();
    }

    @Test
    void remainingDecrements() {
        String key = "fw-rem-" + System.nanoTime();
        RateLimitResult r1 = limiter.tryAcquire(key);
        RateLimitResult r2 = limiter.tryAcquire(key);
        assertThat(r1.remaining()).isGreaterThan(r2.remaining());
    }
}
