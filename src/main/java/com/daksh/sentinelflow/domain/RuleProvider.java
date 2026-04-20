package com.daksh.sentinelflow.domain;

import org.springframework.stereotype.Component;

@Component
public class RuleProvider {
    
    public RateLimitRule findRule(String resource, String key){
        return new RateLimitRule(resource,100,60,"fixed_window");
    }

}
