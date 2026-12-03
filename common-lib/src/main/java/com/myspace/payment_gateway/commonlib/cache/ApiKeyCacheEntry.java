package com.myspace.payment_gateway.commonlib.cache;

import com.myspace.payment_gateway.commonlib.enums.Environment;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApiKeyCacheEntry (
        String keyId,
        String keySecretHash,
        String prevKeySecretHash,
        LocalDateTime gracePeriodExpiredAt,
        UUID merchantId,
        Environment environment,
        boolean enabled
) {
    public boolean isInGracePeriod() {
        return enabled && gracePeriodExpiredAt !=null && gracePeriodExpiredAt.isBefore(LocalDateTime.now());
    }
}
