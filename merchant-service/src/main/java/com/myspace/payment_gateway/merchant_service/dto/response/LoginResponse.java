package com.myspace.payment_gateway.merchant_service.dto.response;

public record LoginResponse (
        MerchantResponse merchantResponse,
        Tokens tokens
) {
}
