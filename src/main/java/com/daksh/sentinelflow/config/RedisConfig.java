package com.daksh.sentinelflow.config;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Jedis;
import java.time.Duration;

@Configuration
public class RedisConfig {

    @Bean(destroyMethod = "close")
    public JedisPool jedisPool(
            @Value("${sentinelflow.redis.host}") String host,
            @Value("${sentinelflow.redis.port}") int port,
            @Value("${sentinelflow.redis.timeout-ms}") int timeoutMs,
            @Value("${sentinelflow.redis.pool.max-total}") int maxTotal,
            @Value("${sentinelflow.redis.pool.max-idle}") int maxIdle,
            @Value("${sentinelflow.redis.pool.min-idle}") int minIdle
    ) {
        GenericObjectPoolConfig<Jedis> poolConfig = new GenericObjectPoolConfig<>();
        poolConfig.setMaxTotal(maxTotal);
        poolConfig.setMaxIdle(maxIdle);
        poolConfig.setMinIdle(minIdle);
        poolConfig.setTestOnBorrow(true);
        poolConfig.setTestWhileIdle(true);
        poolConfig.setTimeBetweenEvictionRuns(Duration.ofSeconds(30));

        return new JedisPool(poolConfig, host, port, timeoutMs);
    }
}