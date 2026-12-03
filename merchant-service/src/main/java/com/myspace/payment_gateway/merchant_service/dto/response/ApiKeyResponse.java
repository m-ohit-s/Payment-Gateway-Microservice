package com.myspace.payment_gateway.merchant_service.dto.response;

import com.myspace.payment_gateway.commonlib.enums.Environment;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApiKeyResponse (
        UUID id,
        String keyId,
        Environment environment,
        boolean enabled,
        LocalDateTime lastUsedAt,
        LocalDateTime createdAt,
        LocalDateTime rotatedAt
) {
}
