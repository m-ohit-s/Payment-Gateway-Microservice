package com.myspace.payment_gateway.payment_service.client;

import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorResponse;
import com.myspace.payment_gateway.commonlib.dto.VaultChargeRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "vault-service", path = "/internal/vault", url = "${VAULT_SERVICE_URI:}")
public interface VaultServiceClient {
    @PostMapping("/client")
    PaymentProcessorResponse charge(@RequestBody VaultChargeRequest request);
}
