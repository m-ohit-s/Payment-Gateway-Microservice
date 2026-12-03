package com.myspace.payment_gateway.merchant_service.dto.request;

import com.myspace.payment_gateway.commonlib.enums.Environment;

public record CreateApiKeyRequest (
        Environment environment
) {

}
