package com.harshith.ratelimiter;

import com.harshith.ratelimiter.algorithm.TokenBucketLimiter;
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
class TokenBucketLimiterTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    static TokenBucketLimiter limiter;

    @BeforeAll
    static void setup() {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(redis.getHost(), redis.getFirstMappedPort());
        factory.afterPropertiesSet();
        StringRedisTemplate template = new StringRedisTemplate(factory);
        template.afterPropertiesSet();
        // capacity=5, refill=2 tokens/sec
        limiter = new TokenBucketLimiter(template, RateLimiterConfig.tokenBucket(5, 2));
    }

    @Test
    void burstAllowed() {
        String key = "tb-burst-" + System.nanoTime();
        for (int i = 0; i < 5; i++) {
            assertThat(limiter.tryAcquire(key).allowed()).isTrue();
        }
    }

    @Test
    void sixthDeniedAfterBurst() {
        String key = "tb-6th-" + System.nanoTime();
        for (int i = 0; i < 5; i++) limiter.tryAcquire(key);
        assertThat(limiter.tryAcquire(key).allowed()).isFalse();
    }

    @Test
    void remainingDecrementsWithEachRequest() {
        String key = "tb-rem-" + System.nanoTime();
        RateLimitResult r1 = limiter.tryAcquire(key);
        RateLimitResult r2 = limiter.tryAcquire(key);
        assertThat(r1.remaining()).isGreaterThan(r2.remaining());
    }
}
