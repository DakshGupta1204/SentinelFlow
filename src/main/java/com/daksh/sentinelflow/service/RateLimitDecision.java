package com.daksh.sentinelflow.service;

import java.time.Instant;

public record RateLimitDecision(
    boolean allowed,
    int remaining,
    Instant resetAt,
    int limit,
    String algorithm
){}
