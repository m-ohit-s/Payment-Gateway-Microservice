package com.myspace.payment_gateway.payment_service.processor;

import com.myspace.payment_gateway.commonlib.enums.PaymentMethod;
import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorRequest;
import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentProcessorRouter {

    private final Map<PaymentMethod, PaymentProcessor> paymentProcessors;

    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        PaymentProcessor paymentProcessor = paymentProcessors.get(request.paymentMethod());
        if (paymentProcessor == null) {
            throw new IllegalArgumentException("Payment method not supported: " + request.paymentMethod());
        }
        return paymentProcessor.charge(request);
    }
}
