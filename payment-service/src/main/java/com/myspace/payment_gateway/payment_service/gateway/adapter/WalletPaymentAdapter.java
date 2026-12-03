package com.myspace.payment_gateway.payment_service.gateway.adapter;

import com.myspace.payment_gateway.commonlib.enums.PaymentMethod;
import com.myspace.payment_gateway.payment_service.gateway.PaymentAdapter;
import com.myspace.payment_gateway.payment_service.gateway.dto.PaymentRequest;
import com.myspace.payment_gateway.payment_service.gateway.dto.PaymentResult;
import com.myspace.payment_gateway.payment_service.processor.PaymentProcessorRouter;
import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorRequest;
import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WalletPaymentAdapter implements PaymentAdapter {

    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    public PaymentResult initiate(PaymentRequest paymentRequest) {
        log.info("initiate paymentRequest with WalletPaymentAdapter: {}", paymentRequest);
        try {
            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.nonCard(
                    paymentRequest.paymentId(),
                    paymentRequest.amount(),
                    PaymentMethod.WALLET,
                    paymentRequest.methodDetails()
            );

            PaymentProcessorResponse response = paymentProcessorRouter.charge(paymentProcessorRequest);
            return switch (response) {
                case PaymentProcessorResponse.Failure failure ->
                        new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
                case PaymentProcessorResponse.Pending pending ->
                        new PaymentResult.Pending(pending.processorReference());
                case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            };
        } catch (Exception e) {
            log.warn("Wallet failed with WalletPaymentAdapter: {}", paymentRequest);
            return new PaymentResult.Failure("WALLET_FAILED", e.getMessage());
        }
    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return new PaymentResult.Success("WALLET_REF");
    }
}
