package com.daksh.sentinelflow.domain;

public record RateLimitRule(
    String resource,
    int limit,
    int windowSeconds,
    String algorithm
) {}
