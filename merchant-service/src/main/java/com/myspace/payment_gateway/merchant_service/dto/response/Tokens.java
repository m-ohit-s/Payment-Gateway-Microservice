package com.myspace.payment_gateway.merchant_service.dto.response;

public record Tokens (
        String accessToken,
        String refreshToken
){
}
