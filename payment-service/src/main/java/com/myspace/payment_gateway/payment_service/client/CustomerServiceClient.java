package com.myspace.payment_gateway.payment_service.client;

import com.myspace.payment_gateway.commonlib.dto.FindOrCreateCustomerRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(name = "merchant-service", path = "/internal/customers", url = "${MERCHANT_SERVICE_URI:}")
public interface CustomerServiceClient {
    @PostMapping
    UUID findOrCreateCustomer(@RequestBody FindOrCreateCustomerRequest request);
}
