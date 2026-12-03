package com.myspace.payment_gateway.merchant_service.service.impls;

import com.myspace.payment_gateway.commonlib.exceptions.ResourceNotFoundException;
import com.myspace.payment_gateway.merchant_service.dto.response.ApiKeyLookupResponse;
import com.myspace.payment_gateway.merchant_service.entity.ApiKey;
import com.myspace.payment_gateway.merchant_service.mapper.ApiKeyMapper;
import com.myspace.payment_gateway.merchant_service.repository.ApiKeyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApiKeyLookupService {
    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyMapper apiKeyMapper;

    public ApiKeyLookupResponse findKeyById(String keyId) {
        ApiKey apiKey = apiKeyRepository.findByKeyId(keyId)
                .orElseThrow(() -> new ResourceNotFoundException("API_KEY", keyId));

        return apiKeyMapper.toApiKeyLookupResponse(apiKey);
    }
}
