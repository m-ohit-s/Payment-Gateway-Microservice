package com.myspace.payment_gateway.merchant_service.service;

import com.myspace.payment_gateway.merchant_service.dto.request.LoginRequest;
import com.myspace.payment_gateway.merchant_service.dto.request.MerchantSignupRequest;
import com.myspace.payment_gateway.merchant_service.dto.response.LoginResponse;
import com.myspace.payment_gateway.merchant_service.dto.response.MerchantResponse;
import com.myspace.payment_gateway.merchant_service.dto.response.Tokens;
import jakarta.validation.Valid;

public interface IAuthService {
    MerchantResponse signup(MerchantSignupRequest request);

    LoginResponse login(@Valid LoginRequest loginRequest);

    Tokens refresh(String refreshToken);
}
