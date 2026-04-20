package com.daksh.sentinelflow.api.dto;

public record CheckRequest(
    String key,
    String resource,
    Integer cost
){}
