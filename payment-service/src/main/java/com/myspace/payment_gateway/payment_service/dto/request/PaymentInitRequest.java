package com.myspace.payment_gateway.payment_service.dto.request;

import com.myspace.payment_gateway.commonlib.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record PaymentInitRequest(
        @NotNull(message = "order id cannot be null")
        UUID orderId,
        @NotNull(message = "payment method is required")
        PaymentMethod paymentMethod,
        Map<String, Object> methodDetails
) {
}
