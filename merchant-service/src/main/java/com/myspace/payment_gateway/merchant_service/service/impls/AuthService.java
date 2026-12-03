package com.myspace.payment_gateway.merchant_service.service.impls;

import com.myspace.payment_gateway.commonlib.enums.MerchantStatus;
import com.myspace.payment_gateway.commonlib.enums.UserRole;
import com.myspace.payment_gateway.commonlib.exceptions.BusinessRuleViolationException;
import com.myspace.payment_gateway.commonlib.exceptions.DuplicateResourceException;
import com.myspace.payment_gateway.commonlib.exceptions.ResourceNotFoundException;
import com.myspace.payment_gateway.commonlib.util.RandomizerUtil;
import com.myspace.payment_gateway.merchant_service.dto.request.LoginRequest;
import com.myspace.payment_gateway.merchant_service.dto.request.MerchantSignupRequest;
import com.myspace.payment_gateway.merchant_service.dto.response.LoginResponse;
import com.myspace.payment_gateway.merchant_service.dto.response.MerchantResponse;
import com.myspace.payment_gateway.merchant_service.dto.response.Tokens;
import com.myspace.payment_gateway.merchant_service.entity.AppUser;
import com.myspace.payment_gateway.merchant_service.entity.Merchant;
import com.myspace.payment_gateway.merchant_service.entity.RefreshToken;
import com.myspace.payment_gateway.merchant_service.mapper.MerchantMapper;
import com.myspace.payment_gateway.merchant_service.repository.AppUserRepository;
import com.myspace.payment_gateway.merchant_service.repository.MerchantRepository;
import com.myspace.payment_gateway.merchant_service.repository.RefreshTokenRepository;
import com.myspace.payment_gateway.merchant_service.security.JwtUtil;
import com.myspace.payment_gateway.merchant_service.security.TokenHashUtil;
import com.myspace.payment_gateway.merchant_service.service.IAuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService implements IAuthService {

    private final MerchantRepository merchantRepository;
    private final AppUserRepository appUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final MerchantMapper merchantMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public MerchantResponse signup(MerchantSignupRequest request) {

        if (merchantRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("DUPLICATE_MERCHANT", "Merchant with email already exists");
        }

        Merchant merchant = Merchant.builder()
                .name(request.name())
                .email(request.email())
                .businessType(request.businessType())
                .businessName(request.businessName())
                .merchantStatus(MerchantStatus.PENDING_KYC)
                .build();

        merchant = merchantRepository.save(merchant);

        AppUser appUser = AppUser.builder()
                .merchant(merchant)
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(UserRole.OWNER)
                .build();

        appUserRepository.save(appUser);

        return merchantMapper.toMerchantResponse(merchant);
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest loginRequest) {

        AppUser appUser = appUserRepository.findByEmail(loginRequest.email())
                .orElseThrow(() -> new BusinessRuleViolationException("INVALID_CREDENTIALS", "Invalid email or password"));

        if (!passwordEncoder.matches(loginRequest.password(), appUser.getPasswordHash())) {
            throw new BusinessRuleViolationException("INVALID_CREDENTIALS", "Invalid email or password");
        }
        Merchant merchant = appUser.getMerchant();
        String accessToken = jwtUtil.generateAccessToken(
                appUser.getEmail(),
                merchant.getId(),
                appUser.getRole().name(),
                appUser.getTokenVersion()
        );
        String refreshToken = RandomizerUtil.randomBase64(32);

        RefreshToken token = RefreshToken.builder()
                .tokenHash(TokenHashUtil.encryptToken(refreshToken))
                .appUser(appUser)
                .build();
        refreshTokenRepository.save(token);

        return new LoginResponse(
                merchantMapper.toMerchantResponse(merchant),
                new Tokens(accessToken, refreshToken)
        );
    }

    @Override
    @Transactional
    public Tokens refresh(String refreshToken) {
        String tokenHash = TokenHashUtil.encryptToken(refreshToken);
        RefreshToken token = refreshTokenRepository.findByTokenHashAndIsEnabledTrueAndExpiresAtAfter(tokenHash, LocalDateTime.now())
                .orElseThrow(() -> new ResourceNotFoundException("REFRESH_TOKEN", tokenHash));
        token.setEnabled(false);
        AppUser appUser = token.getAppUser();
        String accessToken = jwtUtil.generateAccessToken(
                appUser.getEmail(),
                appUser.getMerchant().getId(),
                appUser.getRole().name(),
                appUser.getTokenVersion()
        );
        String newRefreshToken = RandomizerUtil.randomBase64(32);
        RefreshToken newToken = RefreshToken.builder()
                .tokenHash(TokenHashUtil.encryptToken(newRefreshToken))
                .appUser(appUser)
                .build();
        refreshTokenRepository.save(newToken);
        return new Tokens(accessToken, newRefreshToken);
    }
}
