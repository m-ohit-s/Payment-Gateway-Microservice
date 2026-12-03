package com.myspace.payment_gateway.merchant_service.mapper;

import com.myspace.payment_gateway.merchant_service.dto.response.ApiKeyLookupResponse;
import com.myspace.payment_gateway.merchant_service.dto.response.ApiKeyResponse;
import com.myspace.payment_gateway.merchant_service.dto.response.CreateApiKeyResponse;
import com.myspace.payment_gateway.merchant_service.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ApiKeyMapper {
    CreateApiKeyResponse toCreateApiKeyResponse(ApiKey apiKey);
    List<ApiKeyResponse> toListApiKeyResponse(List<ApiKey> apiKeys);

    @Mapping(source = "merchant.id", target = "merchantId")
    ApiKeyLookupResponse toApiKeyLookupResponse(ApiKey apiKey);
}
