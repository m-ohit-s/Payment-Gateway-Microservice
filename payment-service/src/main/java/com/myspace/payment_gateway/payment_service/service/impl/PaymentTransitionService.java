package com.myspace.payment_gateway.payment_service.service.impl;

import com.myspace.payment_gateway.commonlib.context.MerchantContext;
import com.myspace.payment_gateway.commonlib.enums.PaymentActor;
import com.myspace.payment_gateway.commonlib.enums.PaymentEvent;
import com.myspace.payment_gateway.commonlib.enums.PaymentStatus;
import com.myspace.payment_gateway.payment_service.entity.Payment;
import com.myspace.payment_gateway.payment_service.entity.PaymentTransitionLog;
import com.myspace.payment_gateway.payment_service.repository.PaymentTransitionLogRepository;
import com.myspace.payment_gateway.payment_service.statemachine.PaymentStateMachine;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {
    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;
    private final MerchantContext merchantContext;

    @Transactional
    public PaymentStatus apply(Payment payment, PaymentEvent paymentEvent) {
        PaymentStatus next = paymentStateMachine.transition(payment.getStatus(), paymentEvent);
        PaymentTransitionLog paymentTransitionLog = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(payment.getStatus())
                .paymentEvent(paymentEvent)
                .toStatus(next)
                .actor(getPaymentActor())
                .occurredAt(LocalDateTime.now())
                .build();
        payment.setStatus(next);
        paymentTransitionLogRepository.save(paymentTransitionLog);
        return next;
    }

    private PaymentActor getPaymentActor() {
        try {
            String keyId = merchantContext.getKeyId();
            UUID merchantID = merchantContext.getMerchantId();

            if (keyId != null && !keyId.isBlank()) {
                return PaymentActor.CUSTOMER;
            }
            if (merchantID != null) {
                return PaymentActor.MERCHANT;
            }
        } catch (Exception ignored) {}
        return PaymentActor.SYSTEM;
    }
}
