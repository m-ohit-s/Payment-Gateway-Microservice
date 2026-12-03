package com.myspace.payment_gateway.payment_service.service.impl;

import com.myspace.payment_gateway.commonlib.dto.PaymentSettlementView;
import com.myspace.payment_gateway.commonlib.enums.PaymentStatus;
import com.myspace.payment_gateway.payment_service.api.IPaymentLookupService;
import com.myspace.payment_gateway.payment_service.entity.Payment;
import com.myspace.payment_gateway.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentLookupService implements IPaymentLookupService {
    private final PaymentRepository paymentRepository;
    private final PaymentTransitionService paymentTransitionService;

    @Override
    @Transactional
    public List<PaymentSettlementView> findUnsettledCapturedPayments(UUID merchantId) {
        List<Payment> payments = paymentRepository.findByMerchantIdAndStatusForUpdate(merchantId, PaymentStatus.CAPTURED);
        return payments.stream().map(payment ->
            new PaymentSettlementView(
                    payment.getId(),
                    payment.getAmount().getAmountUnits(),
                    0,
                    payment.getAmount().getCurrency()
            )
        ).toList();
    }

    @Override
    @Transactional
    public void markSettled(List<UUID> settledPaymentIds) {
        LocalDateTime now = LocalDateTime.now();
        List<Payment> payments = paymentRepository.findAllById(settledPaymentIds);
        payments.forEach(payment -> {
            payment.setStatus(PaymentStatus.SETTLED);
            payment.setSettledAt(now);
        });
        paymentRepository.saveAll(payments);
    }
}
