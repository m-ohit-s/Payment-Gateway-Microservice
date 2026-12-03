package com.myspace.payment_gateway.apigateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtVerifier {

    @Value("${jwt.secret-key}") private String secretKey;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public Claims verify(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractMerchantId(Claims claims) {
        return claims.get("merchantId", String.class);
    }

    public String extractRole(Claims claims) {
        return claims.get("role", String.class);
    }

    public Long extractTokenVersion(Claims claims) {
        return Long.valueOf(claims.get("tokenVersion").toString());
    }
}
