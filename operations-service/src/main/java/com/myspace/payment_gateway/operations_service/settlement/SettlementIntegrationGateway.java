package com.myspace.payment_gateway.operations_service.settlement;


import com.myspace.payment_gateway.commonlib.dto.PaymentSettlementView;
import com.myspace.payment_gateway.commonlib.dto.SettlementBankDetails;
import com.myspace.payment_gateway.operations_service.client.MerchantServiceClient;
import com.myspace.payment_gateway.operations_service.client.PaymentServiceClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SettlementIntegrationGateway {
    private final PaymentServiceClient paymentServiceClient;
    private final MerchantServiceClient merchantServiceClient;

    @CircuitBreaker(name = "payment-service")
    @Retry(name = "payment-service")
    public List<PaymentSettlementView> getUnsettledCapturedPayments(UUID merchantId) {
        return paymentServiceClient.getUnsettledCapturedPayments(merchantId);
    }

    @CircuitBreaker(name = "payment-service")
    @Retry(name = "payment-service")
    public void markPaymentSettled(List<UUID> settledPaymentIds) {
        paymentServiceClient.markPaymentSettled(settledPaymentIds);
    }

    @CircuitBreaker(name = "merchant-service")
    @Retry(name = "merchant-service")
    SettlementBankDetails getSettlementBankDetails(UUID merchantId) {
        return merchantServiceClient.getSettlementBankDetails(merchantId);
    }
}
