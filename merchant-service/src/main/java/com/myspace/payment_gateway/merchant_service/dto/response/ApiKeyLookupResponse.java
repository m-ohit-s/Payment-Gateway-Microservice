package com.myspace.payment_gateway.merchant_service.dto.response;


import com.myspace.payment_gateway.commonlib.enums.Environment;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApiKeyLookupResponse (
        UUID id,
        String keyId,
        String keySecretHash,
        String prevKeySecretHash,
        LocalDateTime gracePeriodExpiredAt,
        UUID merchantId,
        Environment environment,
        boolean enabled
) {
}
