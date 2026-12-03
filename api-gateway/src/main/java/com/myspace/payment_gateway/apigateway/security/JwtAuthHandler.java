package com.myspace.payment_gateway.apigateway.security;

import com.myspace.payment_gateway.apigateway.client.MerchantLookupClient;
import com.myspace.payment_gateway.commonlib.cache.AuthCache;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthHandler {

    private final JwtVerifier jwtVerifier;
    private final MerchantLookupClient merchantLookupClient;
    private final AuthCache authCache;

    public Map<String, String> authenticate(String token) {
        Claims claims;

        try {
            claims = jwtVerifier.verify(token);
            String merchantId = jwtVerifier.extractMerchantId(claims);
            Long tokenVersionInAccessToken = jwtVerifier.extractTokenVersion(claims);
            Long cachedVersion = authCache.get(merchantId).orElseGet(() -> loadAndCache(merchantId));
            if (cachedVersion == null) {
                throw new GatewayAuthenticationException("Invalid or Missing Token Version");
            }
            if (!tokenVersionInAccessToken.equals(cachedVersion)) {
                throw new GatewayAuthenticationException("Invalid or expired token");
            }
        } catch (Exception e) {
            throw new GatewayAuthenticationException("Invalid or expired token");
        }
        return Map.of(
                "X-Merchant-Id", jwtVerifier.extractMerchantId(claims),
                "X-User-Role", jwtVerifier.extractRole(claims)
        );
    }

    private Long loadAndCache(String merchantId) {
        try {
            Long tokenVersion = merchantLookupClient.getTokenVersion(merchantId).orElseThrow(() -> new GatewayAuthenticationException("Invalid or Missing Token Version"));
            authCache.put(merchantId, tokenVersion);
            return tokenVersion;
        } catch (Exception e) {
            log.warn("Token Version Lookup Failed merchant id: {}", merchantId, e);
            return null;
        }
    }
}
