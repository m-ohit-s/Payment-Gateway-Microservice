package com.myspace.payment_gateway.vault_service.processor;

import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorRequest;
import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorResponse;
import com.myspace.payment_gateway.commonlib.util.RandomizerUtil;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Bulkhead(name = "vault-card-processor", type = Bulkhead.Type.THREADPOOL)
@Component
public class CardPaymentProcessor {
    public static final String PAN_CARD_DECLINED = "4000000000000002";
    public static final String PAN_CARD_EXPIRED = "4000000000000003";

    public CompletableFuture<PaymentProcessorResponse> charge(PaymentProcessorRequest request) {
        String pan = request.pan();
        if (PAN_CARD_DECLINED.equals(pan)) {
            return CompletableFuture.completedFuture(new PaymentProcessorResponse.Failure("CARD_DECLINED", "card declined by bank"));
        }
        if (PAN_CARD_EXPIRED.equals(pan)) {
            return CompletableFuture.completedFuture(new PaymentProcessorResponse.Failure("CARD_EXPIRED", "card expired"));
        }
        String processorRef = "CARD_PROCESSOR_REF_" + RandomizerUtil.randomBase64(16);
        return CompletableFuture.completedFuture(new PaymentProcessorResponse.Pending(processorRef));
    }
}
