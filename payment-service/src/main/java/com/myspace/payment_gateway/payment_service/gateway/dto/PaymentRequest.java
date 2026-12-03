package com.myspace.payment_gateway.payment_service.gateway.dto;


import com.myspace.payment_gateway.commonlib.entity.Money;
import com.myspace.payment_gateway.commonlib.enums.PaymentMethod;

import java.util.Map;
import java.util.UUID;


public record PaymentRequest(
        UUID paymentId,
        UUID merchantId,
        UUID orderId,
        Money amount,
        PaymentMethod method,
        Map<String, Object> methodDetails
) {

}
