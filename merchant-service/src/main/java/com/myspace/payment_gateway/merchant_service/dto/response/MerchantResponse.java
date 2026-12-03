package com.myspace.payment_gateway.merchant_service.dto.response;

import com.myspace.payment_gateway.commonlib.enums.BusinessType;
import com.myspace.payment_gateway.commonlib.enums.MerchantStatus;

import java.util.UUID;

public record MerchantResponse (
    UUID id,
    String name,
    String email,
    String businessName,
    BusinessType businessType,
    MerchantStatus merchantStatus
) {
}
