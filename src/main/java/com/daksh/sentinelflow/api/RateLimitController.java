package com.daksh.sentinelflow.api;

import com.daksh.sentinelflow.api.dto.CheckRequest;
import com.daksh.sentinelflow.api.dto.CheckResponse;
import com.daksh.sentinelflow.domain.RateLimitRule;
import com.daksh.sentinelflow.domain.RuleProvider;
import com.daksh.sentinelflow.service.RateLimitDecision;
import com.daksh.sentinelflow.service.RateLimiter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1")
public class RateLimitController {
    
    private final RateLimiter rateLimiter;
    private final RuleProvider ruleProvider;

    public RateLimitController(RateLimiter rateLimiter, RuleProvider ruleProvider){
        this.rateLimiter = rateLimiter;
        this.ruleProvider = ruleProvider;
    }

    @PostMapping("/check")
    public ResponseEntity<CheckResponse> check(@RequestBody CheckRequest request) {
        
        if(request == null  || isBlank(request.key()) || isBlank(request.resource())){
            return ResponseEntity.badRequest().build();
        }

        int cost = (request.cost() == null || request.cost() <= 0) ? 1 : request.cost();

        RateLimitRule rule = ruleProvider.findRule(request.resource(), request.key());

        RateLimitDecision decision = rateLimiter.check(request.key(), request.resource(), cost, rule);

        CheckResponse response = new CheckResponse(decision.allowed(), decision.remaining(), decision.resetAt(), decision.limit(), decision.algorithm());
        
        return ResponseEntity.ok(response);
    }

    private boolean isBlank(String value){
        return value == null || value.isBlank();
    }
    

}
