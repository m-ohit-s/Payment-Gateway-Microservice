package com.myspace.payment_gateway.commonlib.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
public class RedisAuthCache implements AuthCache{

    private final StringRedisTemplate redisTemplate;
    private static final String PREFIX = "auth_";
    private static final Duration TTL = Duration.ofMinutes(5);

    @Override
    public Optional<Long> get(String id) {
        try {
            String value = redisTemplate.opsForValue().get(PREFIX + id);
            if (value == null) {
                return Optional.empty();
            }
            return Optional.of(Long.valueOf(value));
        } catch (Exception e) {
            log.warn("Redis Failed with exception for get {}: {}", id, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void put(String id, Long entry) {
        try {
            redisTemplate.opsForValue()
                    .set(PREFIX + id, entry.toString(), TTL);
        } catch (Exception e) {
            log.warn("Redis Failed with exception for put {}: {}", id, e.getMessage());
        }
    }

    @Override
    public void evict(String keyId) {
        redisTemplate.delete(PREFIX + keyId);
    }
}
