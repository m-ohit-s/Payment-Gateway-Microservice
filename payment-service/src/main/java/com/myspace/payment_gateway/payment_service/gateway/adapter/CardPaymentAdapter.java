package com.myspace.payment_gateway.payment_service.gateway.adapter;

import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorResponse;
import com.myspace.payment_gateway.commonlib.dto.VaultChargeRequest;
import com.myspace.payment_gateway.payment_service.client.VaultServiceClient;
import com.myspace.payment_gateway.payment_service.gateway.PaymentAdapter;
import com.myspace.payment_gateway.payment_service.gateway.dto.PaymentRequest;
import com.myspace.payment_gateway.payment_service.gateway.dto.PaymentResult;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CardPaymentAdapter implements PaymentAdapter {

    private final VaultServiceClient vaultServiceClient;

    @Override
    @CircuitBreaker(name = "vault-service")
    @Retry(name = "vault-service")
    public PaymentResult initiate(PaymentRequest paymentRequest) {
        String token = paymentRequest.methodDetails().get("token").toString();
        PaymentProcessorResponse response = vaultServiceClient.charge(
                new VaultChargeRequest(
                        paymentRequest.paymentId(),
                        token,
                        paymentRequest.amount(),
                        paymentRequest.methodDetails()
                )
        );
        return switch (response) {
            case PaymentProcessorResponse.Failure failure ->
                    new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
            case PaymentProcessorResponse.Pending pending -> new PaymentResult.Pending(pending.processorReference());
            case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
        };
    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return new PaymentResult.Success("CARD_REF");
    }
}
