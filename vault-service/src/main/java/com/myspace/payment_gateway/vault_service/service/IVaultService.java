package com.myspace.payment_gateway.vault_service.service;


import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorResponse;
import com.myspace.payment_gateway.commonlib.entity.Money;
import com.myspace.payment_gateway.vault_service.dto.request.TokenizeRequest;
import com.myspace.payment_gateway.vault_service.dto.response.TokenizeResponse;

import java.util.Map;
import java.util.UUID;

public interface IVaultService {
    TokenizeResponse tokenize(UUID merchantId, TokenizeRequest tokenizeRequest);

    PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails);
}
