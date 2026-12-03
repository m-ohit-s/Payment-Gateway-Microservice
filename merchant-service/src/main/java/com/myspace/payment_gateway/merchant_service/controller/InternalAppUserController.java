package com.myspace.payment_gateway.merchant_service.controller;

import com.myspace.payment_gateway.merchant_service.service.impls.AppUserLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/app-user")
public class InternalAppUserController {

    private final AppUserLookupService appUserLookupService;

    @GetMapping("/{merchantId}")
    Optional<Long> getTokenVersion(@PathVariable String merchantId) {
        return appUserLookupService.getTokenVersion(UUID.fromString(merchantId));
    }
}
