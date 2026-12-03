package com.myspace.payment_gateway.payment_service.gateway;


import com.myspace.payment_gateway.payment_service.gateway.dto.PaymentRequest;
import com.myspace.payment_gateway.payment_service.gateway.dto.PaymentResult;

import java.util.UUID;

public interface PaymentAdapter {
    PaymentResult initiate(PaymentRequest paymentRequest);

    PaymentResult capture(UUID paymentId);
}
