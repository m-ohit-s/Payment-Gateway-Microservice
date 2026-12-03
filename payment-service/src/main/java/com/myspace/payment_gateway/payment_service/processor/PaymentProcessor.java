package com.myspace.payment_gateway.payment_service.processor;

import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorRequest;
import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorResponse;

public interface PaymentProcessor {
    PaymentProcessorResponse charge(PaymentProcessorRequest request);
}