package com.daksh.sentinelflow.service;

import com.daksh.sentinelflow.domain.RateLimitRule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.time.Instant;
import java.util.List;

@Service
@Primary
public class RedisFixedWindowRateLimiter implements RateLimiter {

    private final JedisPool jedisPool;
    private final boolean failOpen;

    public RedisFixedWindowRateLimiter(
            JedisPool jedisPool,
            @Value("${sentinelflow.rate-limiter.fail-open:true}") boolean failOpen
    ) {
        this.jedisPool = jedisPool;
        this.failOpen = failOpen;
    }

    // Atomic script:
    // 1) INCRBY counter
    // 2) if key created in this call, set EXPIRE windowSeconds
    private static final String LUA_INCR_EXPIRE = """
        local current = redis.call('INCRBY', KEYS[1], ARGV[1])
        if current == tonumber(ARGV[1]) then
            redis.call('EXPIRE', KEYS[1], ARGV[2])
        end
        return current
        """;

    @Override
    public RateLimitDecision check(String key, String resource, int cost, RateLimitRule rule) {
        long nowEpochSec = Instant.now().getEpochSecond();
        long windowStart = (nowEpochSec / rule.windowSeconds()) * rule.windowSeconds();
        long windowEndExclusive = windowStart + rule.windowSeconds();
        Instant resetAt = Instant.ofEpochSecond(windowEndExclusive);

        String redisKey = buildKey(resource, key, windowStart);

        try (Jedis jedis = jedisPool.getResource()) {
            Object raw = jedis.eval(
                    LUA_INCR_EXPIRE,
                    List.of(redisKey),
                    List.of(String.valueOf(cost), String.valueOf(rule.windowSeconds()))
            );

            long used = ((Number) raw).longValue();
            boolean allowed = used <= rule.limit();
            int remaining = (int) Math.max(0, (long) rule.limit() - used);

            return new RateLimitDecision(
                    allowed,
                    remaining,
                    resetAt,
                    rule.limit(),
                    rule.algorithm()
            );
        } catch (Exception ex) {
            // Graceful degradation policy
            if (failOpen) {
                return new RateLimitDecision(
                        true,
                        rule.limit(),
                        resetAt,
                        rule.limit(),
                        rule.algorithm()
                );
            }
            return new RateLimitDecision(
                    false,
                    0,
                    resetAt,
                    rule.limit(),
                    rule.algorithm()
            );
        }
    }

    private String buildKey(String resource, String key, long windowStart) {
        return "fixed:" + resource + ":" + key + ":" + windowStart;
    }
}