package com.myspace.payment_gateway.merchant_service.service;



import com.myspace.payment_gateway.merchant_service.dto.request.CreateApiKeyRequest;
import com.myspace.payment_gateway.merchant_service.dto.response.ApiKeyResponse;
import com.myspace.payment_gateway.merchant_service.dto.response.CreateApiKeyResponse;

import java.util.List;
import java.util.UUID;

public interface IApiKeyService {
    CreateApiKeyResponse create(UUID merchantId, CreateApiKeyRequest createApiKeyRequest);

    List<ApiKeyResponse> list(UUID merchantId);

    void revoke(UUID merchantId, UUID keyId);

    CreateApiKeyResponse rotate(UUID merchantId, UUID keyId);
}
