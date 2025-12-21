# Distributed Rate Limiter

Pluggable rate limiting library for Spring Boot with three algorithms backed by atomic Redis Lua scripts.

## Algorithms

| Algorithm | Description | Best for |
|-----------|-------------|----------|
| Token Bucket | Tokens refill at a fixed rate. Allows bursts up to capacity. | APIs tolerating short bursts |
| Sliding Window | Counts requests in a rolling window using Redis ZSET. | Smooth, accurate limiting |
| Fixed Window | Counts requests per discrete time window. | Simple cases, lowest overhead |

## Usage

Add the starter dependency and annotate any Spring bean method:

```java
@GetMapping("/api/search")
@RateLimit(limit = 100, windowSeconds = 60, key = "#userId", algorithm = Algorithm.SLIDING_WINDOW)
public SearchResponse search(@RequestParam String userId, ...) { ... }
```

The `key` parameter is a SpEL expression evaluated against the method arguments.

## Quick Start

```bash
docker-compose up redis
mvn -pl demo spring-boot:run
```

Then hit the demo endpoints:

```bash
curl http://localhost:8080/api/public
curl "http://localhost:8080/api/user?userId=alice"
```

After 10 requests to `/api/public`, the response will be `429 Too Many Requests`.

## Running Tests

```bash
mvn -pl lib test
```

Tests use Testcontainers to spin up a real Redis instance. Each algorithm has dedicated tests covering burst, deny, and remaining-count behavior.

## Algorithm Comparison

```
Token Bucket  -- allows burst up to capacity, smooth refill
Sliding Window -- most accurate, slightly higher memory (one ZSET entry per request)
Fixed Window  -- simplest, can allow 2x limit at window boundary
```
