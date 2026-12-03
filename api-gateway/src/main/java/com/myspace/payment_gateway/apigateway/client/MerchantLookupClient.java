package com.myspace.payment_gateway.apigateway.client;

import com.myspace.payment_gateway.commonlib.cache.ApiKeyCacheEntry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@FeignClient(name = "merchant-service", path = "/internal", url = "${MERCHANT_SERVICE_URI:}")
public interface MerchantLookupClient {

    @GetMapping("/merchants/api-keys/{keyId}")
    ApiKeyCacheEntry findKeyById(@PathVariable String keyId);

    @GetMapping("/app-user/{merchantId}")
    Optional<Long> getTokenVersion(@PathVariable String merchantId);
}
