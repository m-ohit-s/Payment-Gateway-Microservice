package com.myspace.payment_gateway.vault_service.dto.response;

import com.myspace.payment_gateway.commonlib.enums.CardBrand;

public record TokenizeResponse(
    String token,
    String lastFour,
    CardBrand cardBrand,
    Integer expiryMonth,
    Integer expiryYear
) {
}
