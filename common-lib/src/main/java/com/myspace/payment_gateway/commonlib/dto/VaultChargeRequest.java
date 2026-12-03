package com.myspace.payment_gateway.commonlib.dto;

import com.myspace.payment_gateway.commonlib.entity.Money;

import java.util.Map;
import java.util.UUID;

public record VaultChargeRequest(
        UUID paymentId,
        String token,
        Money amount,
        Map<String, Object> methodDetails
) {
}
