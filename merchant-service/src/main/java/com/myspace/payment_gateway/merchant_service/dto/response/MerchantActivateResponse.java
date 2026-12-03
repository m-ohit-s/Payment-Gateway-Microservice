package com.myspace.payment_gateway.merchant_service.dto.response;

import com.myspace.payment_gateway.commonlib.enums.MerchantStatus;

public record MerchantActivateResponse (
        MerchantStatus status
) {
}
