package com.myspace.payment_gateway.merchant_service.controller;

import com.myspace.payment_gateway.commonlib.cache.ApiKeyCacheEntry;
import com.myspace.payment_gateway.merchant_service.dto.response.ApiKeyLookupResponse;
import com.myspace.payment_gateway.merchant_service.service.impls.ApiKeyLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/merchants/api-keys")
@RequiredArgsConstructor
public class InternalApiKeyController {

    private final ApiKeyLookupService apiKeyService;

    @GetMapping("/{keyId}")
    ApiKeyCacheEntry findKeyById(@PathVariable String keyId) {
        ApiKeyLookupResponse apiKey = apiKeyService.findKeyById(keyId);
        return new ApiKeyCacheEntry(
                apiKey.keyId(),
                apiKey.keySecretHash(),
                apiKey.prevKeySecretHash(),
                apiKey.gracePeriodExpiredAt(),
                apiKey.merchantId(),
                apiKey.environment(),
                apiKey.enabled()
        );
    }
}
