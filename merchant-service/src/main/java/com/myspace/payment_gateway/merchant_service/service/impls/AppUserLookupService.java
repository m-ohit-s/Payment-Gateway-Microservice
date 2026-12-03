package com.myspace.payment_gateway.merchant_service.service.impls;

import com.myspace.payment_gateway.merchant_service.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppUserLookupService {
    private final AppUserRepository appUserRepository;

    public Optional<Long> getTokenVersion(UUID merchantId) {
        return appUserRepository.findTokenByMerchantId(merchantId);
    }
}
