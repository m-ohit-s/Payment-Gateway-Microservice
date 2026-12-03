package com.myspace.payment_gateway.payment_service.service;

import com.myspace.payment_gateway.payment_service.dto.request.PaymentInitRequest;
import com.myspace.payment_gateway.payment_service.dto.response.PaymentResponse;

import java.util.UUID;

public interface IPaymentService {
    PaymentResponse initiate (UUID merchantId, PaymentInitRequest paymentInitRequest, String idempotencyKey);

    PaymentResponse capture(UUID merchantId, UUID paymentId);

    void resolveAuthorization(UUID id, boolean b, String bankRef, String errorCode, String errorDescription);
}
