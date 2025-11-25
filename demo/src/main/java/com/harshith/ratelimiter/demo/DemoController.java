package com.harshith.ratelimiter.demo;

import com.harshith.ratelimiter.RateLimiterConfig.Algorithm;
import com.harshith.ratelimiter.starter.RateLimit;
import com.harshith.ratelimiter.starter.RateLimitExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoController {

    @GetMapping("/public")
    @RateLimit(limit = 10, windowSeconds = 60, key = "'public'")
    public ResponseEntity<Map<String, String>> publicEndpoint() {
        return ResponseEntity.ok(Map.of("message", "public endpoint response"));
    }

    @GetMapping("/user")
    @RateLimit(limit = 100, windowSeconds = 60, key = "#userId", algorithm = Algorithm.TOKEN_BUCKET)
    public ResponseEntity<Map<String, String>> userEndpoint(@RequestParam String userId) {
        return ResponseEntity.ok(Map.of("userId", userId, "message", "user endpoint response"));
    }

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<Map<String, Object>> handleRateLimit(RateLimitExceededException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header("Retry-After", String.valueOf(ex.getRetryAfterMs() / 1000))
                .body(Map.of("error", "Rate limit exceeded", "retryAfterMs", ex.getRetryAfterMs()));
    }
}
