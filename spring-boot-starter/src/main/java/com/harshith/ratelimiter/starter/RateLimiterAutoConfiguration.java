package com.harshith.ratelimiter.starter;

import com.harshith.ratelimiter.RedisRateLimiterFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

@AutoConfiguration
@ConditionalOnBean(StringRedisTemplate.class)
public class RateLimiterAutoConfiguration {

    @Bean
    public RedisRateLimiterFactory redisRateLimiterFactory(StringRedisTemplate redis) {
        return new RedisRateLimiterFactory(redis);
    }

    @Bean
    public RateLimitAspect rateLimitAspect(RedisRateLimiterFactory factory) {
        return new RateLimitAspect(factory);
    }
}
