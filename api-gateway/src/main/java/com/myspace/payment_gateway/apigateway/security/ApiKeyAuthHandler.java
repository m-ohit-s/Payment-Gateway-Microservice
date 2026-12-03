package com.myspace.payment_gateway.apigateway.security;

import com.myspace.payment_gateway.apigateway.client.MerchantLookupClient;
import com.myspace.payment_gateway.commonlib.cache.ApiKeyCache;
import com.myspace.payment_gateway.commonlib.cache.ApiKeyCacheEntry;
import com.myspace.payment_gateway.commonlib.exceptions.RateLimitException;
import com.myspace.payment_gateway.commonlib.ratelimit.RateLimitResult;
import com.myspace.payment_gateway.commonlib.ratelimit.RateLimiter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class ApiKeyAuthHandler {
    private static final String BASIC_PREFIX = "Basic ";
    private static final String SECRET_VERIFY_PREFIX = "apikey:secret-verified:";
    private final Duration SECRET_VERIFY_TTL = Duration.ofSeconds(30);
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    private final RateLimiter rateLimiter;
    private final ApiKeyCache apiKeyRedisCache;
    private final MerchantLookupClient merchantLookupClient;
    private final StringRedisTemplate stringRedisTemplate;

    @Value("${app.rate-limit.use-case.api-key.requests-per-minute:60}")
    private int requestsPerMinute;

    public Map<String, String> authenticate(String authHeader, HttpServletResponse response) {
        String[] credentials = decodeBasic(authHeader);
        if (credentials == null || credentials.length < 2) {
            throw new GatewayAuthenticationException("Malformed API Key Header");
        }
        String keyId = credentials[0];
        String rawSecret = credentials[1];

        ApiKeyCacheEntry entry = apiKeyRedisCache.get(keyId).orElseGet(() -> loadAndCache(keyId));
        if (entry == null || !entry.enabled() || !secretMatches(rawSecret, entry)) {
            throw new GatewayAuthenticationException("Invalid or Missing API Key");
        }

        RateLimitResult rateLimitResult = rateLimiter.check(
                "apikey:" + keyId,
                requestsPerMinute,
                60
        );
        if (!rateLimitResult.allowed()) {
            throw new RateLimitException("Too many requests ", rateLimitResult.retryAfterSeconds());
        }
        response.setHeader("X-RateLimit-Limit", String.valueOf(requestsPerMinute));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(rateLimitResult.remaining()));

        return Map.of(
                "X-Merchant-Id", entry.merchantId().toString(),
                "X-Environment", entry.environment().name(),
                "X-Key-Id", entry.keyId()
        );
    }

    private ApiKeyCacheEntry loadAndCache(String keyId) {
        try {
            ApiKeyCacheEntry entry = merchantLookupClient.findKeyById(keyId);
            apiKeyRedisCache.put(keyId, entry);
            return entry;
        } catch (Exception e) {
            log.warn("API Key Lookup Failed keyId: {}", keyId, e);
            return null;
        }
    }

    private boolean secretMatches(String rawSecret, ApiKeyCacheEntry entry) {
        String cachedKey = SECRET_VERIFY_PREFIX + entry.keyId() + ":" + sha256(rawSecret);
        try {
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(cachedKey))) {
                return true;
            }
        } catch (Exception e) {
            log.warn("API Key Cache Verification Failed keyId: {}", entry.keyId(), e);
        }
        boolean matches = PASSWORD_ENCODER.matches(rawSecret, entry.keySecretHash()) ||
                (
                        entry.isInGracePeriod() &&
                                entry.prevKeySecretHash() != null &&
                                PASSWORD_ENCODER.matches(entry.prevKeySecretHash(), rawSecret)
                );

        if (matches) {
            try {
                stringRedisTemplate.opsForValue().set(cachedKey, "true", SECRET_VERIFY_TTL);
            } catch (Exception e) {
                log.warn("API Key Cache Verification Failed keyId: {}", entry.keyId(), e);
            }
        }

        return matches;
    }

    private String[] decodeBasic(String authHeader) {
        String encoded = authHeader.substring(BASIC_PREFIX.length()).trim();
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        int colon = decoded.indexOf(':');
        return new String[]{decoded.substring(0, colon), decoded.substring(colon + 1)};
    }

    private String sha256(String rawSecret) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(rawSecret.getBytes(StandardCharsets.UTF_8));
            return  Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }
}
