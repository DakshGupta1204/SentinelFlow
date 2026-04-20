package com.daksh.sentinelflow.api.dto;
import java.time.Instant;

public record CheckResponse(
    boolean allowed,
    int remaining,
    Instant resetAt,
    int limit,
    String algorithm
) {}
