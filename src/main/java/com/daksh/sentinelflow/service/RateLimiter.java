package com.daksh.sentinelflow.service;
import com.daksh.sentinelflow.domain.RateLimitRule;

public interface RateLimiter {
    RateLimitDecision check(String key,String resource, int cost, RateLimitRule rule);
}
