package com.daksh.sentinelflow.service;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import com.daksh.sentinelflow.domain.RateLimitRule;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class InMemoryFixedWindowRateLimiter implements RateLimiter {
    private final ConcurrentHashMap<String, CounterState> counters = new ConcurrentHashMap<>();

    @Override
    public RateLimitDecision check(String key, String resource, int cost, RateLimitRule rule){
        long nowEpochSec = Instant.now().getEpochSecond();
        long windowStart = (nowEpochSec/rule.windowSeconds())*rule.windowSeconds();
        long windowEndExclusive = windowStart + rule.windowSeconds();

        String counterKey = resource + ":" + key + ":" + windowStart;

        CounterState state = counters.compute(counterKey, (k,existing)->{
            if(existing == null || existing.windowStartEpochSec != windowStart){
                return new CounterState(windowStart,new AtomicInteger(cost));
            }
            existing.count.addAndGet(cost);
            return existing;
        });

        int used = state.count.get();
        boolean allowed = used <= rule.limit();
        int remaining = Math.max(0,rule.limit()-used);

        return new RateLimitDecision(allowed,remaining,Instant.ofEpochSecond(windowEndExclusive),rule.limit(),rule.algorithm());
        
    }

    private static final class CounterState{
        private final long windowStartEpochSec;
        private final AtomicInteger count;

        private CounterState(long windowStartEpochSec, AtomicInteger count){
            this.windowStartEpochSec = windowStartEpochSec;
            this.count = count;
        }
    }
}
