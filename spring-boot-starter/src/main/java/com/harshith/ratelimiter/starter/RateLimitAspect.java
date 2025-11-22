package com.harshith.ratelimiter.starter;

import com.harshith.ratelimiter.RateLimitResult;
import com.harshith.ratelimiter.RateLimiter;
import com.harshith.ratelimiter.RateLimiterConfig;
import com.harshith.ratelimiter.RedisRateLimiterFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.concurrent.ConcurrentHashMap;

@Aspect
public class RateLimitAspect {

    private final RedisRateLimiterFactory factory;
    private final ConcurrentHashMap<String, RateLimiter> limiters = new ConcurrentHashMap<>();
    private final SpelExpressionParser parser = new SpelExpressionParser();

    public RateLimitAspect(RedisRateLimiterFactory factory) {
        this.factory = factory;
    }

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint pjp, RateLimit rateLimit) throws Throwable {
        String resolvedKey = resolveKey(pjp, rateLimit.key());

        String limiterKey = rateLimit.algorithm() + ":" + rateLimit.limit() + ":" + rateLimit.windowSeconds();
        RateLimiter limiter = limiters.computeIfAbsent(limiterKey, k ->
                factory.create(new RateLimiterConfig(rateLimit.limit(), rateLimit.windowSeconds(), rateLimit.algorithm()))
        );

        RateLimitResult result = limiter.tryAcquire(resolvedKey);
        if (!result.allowed()) {
            throw new RateLimitExceededException(resolvedKey, result.retryAfterMs());
        }
        return pjp.proceed();
    }

    private String resolveKey(ProceedingJoinPoint pjp, String spelExpression) {
        Method method = ((MethodSignature) pjp.getSignature()).getMethod();
        EvaluationContext context = new StandardEvaluationContext();

        Parameter[] params = method.getParameters();
        Object[] args = pjp.getArgs();
        for (int i = 0; i < params.length; i++) {
            context.setVariable(params[i].getName(), args[i]);
        }
        context.setVariable("root", new MethodRoot(method.getName()));

        try {
            Object value = parser.parseExpression(spelExpression).getValue(context);
            return value != null ? value.toString() : spelExpression;
        } catch (Exception e) {
            return spelExpression;
        }
    }

    public record MethodRoot(String methodName) {}
}
