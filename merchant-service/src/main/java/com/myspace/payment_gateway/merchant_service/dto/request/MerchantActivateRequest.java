package com.myspace.payment_gateway.merchant_service.dto.request;

public record MerchantActivateRequest(
        String gstId,
        String panId,
        String settlementBankAccount,
        String settlementBankIfsc,
        String settlementBankAccountHolderName
) {
}
