package com.myspace.payment_gateway.payment_service.controller;

import com.myspace.payment_gateway.commonlib.dto.PaymentSettlementView;
import com.myspace.payment_gateway.payment_service.api.IPaymentLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/payments")
@RequiredArgsConstructor
public class InternalPaymentController {
    private final IPaymentLookupService paymentLookupService;

    @GetMapping("/unsettled-captured")
    List<PaymentSettlementView> getUnsettledCapturedPayments(@RequestParam UUID merchantId) {
        return paymentLookupService.findUnsettledCapturedPayments(merchantId);

    }

    @PostMapping
    void markPaymentSettled(@RequestBody List<UUID> settledPaymentIds) {
        paymentLookupService.markSettled(settledPaymentIds);
    }
}
