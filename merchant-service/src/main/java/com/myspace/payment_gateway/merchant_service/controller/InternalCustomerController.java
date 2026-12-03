package com.myspace.payment_gateway.merchant_service.controller;

import com.myspace.payment_gateway.commonlib.dto.FindOrCreateCustomerRequest;
import com.myspace.payment_gateway.merchant_service.service.ICustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/internal/customers")
@RequiredArgsConstructor
public class InternalCustomerController {
    private final ICustomerService customerService;

    @PostMapping
    UUID findOrCreateCustomer(@RequestBody FindOrCreateCustomerRequest request) {
        return customerService.findOrCreate(request.merchantId(), request.email(), request.name(), request.phone());
    }
}
