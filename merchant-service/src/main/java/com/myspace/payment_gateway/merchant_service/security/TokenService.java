package com.myspace.payment_gateway.merchant_service.security;

import com.myspace.payment_gateway.merchant_service.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenService {
    private final AppUserRepository appUserRepository;

    public boolean validateToken(Long tokenVersion, String email) {
        return appUserRepository.existsByEmailAndTokenVersion(email, tokenVersion);
    }
}
