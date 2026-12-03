package com.myspace.payment_gateway.vault_service.controller;

import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorResponse;
import com.myspace.payment_gateway.commonlib.dto.VaultChargeRequest;
import com.myspace.payment_gateway.vault_service.service.IVaultService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/vault")
@RequiredArgsConstructor
public class InternalVaultController {
    private final IVaultService vaultService;

    @PostMapping("/client")
    PaymentProcessorResponse charge(@RequestBody VaultChargeRequest request) {
        return vaultService.charge(request.paymentId(), request.token(), request.amount(), request.methodDetails());
    }
}
