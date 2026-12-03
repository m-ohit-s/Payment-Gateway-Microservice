package com.myspace.payment_gateway.payment_service.api;

import com.myspace.payment_gateway.commonlib.dto.PaymentSettlementView;

import java.util.List;
import java.util.UUID;

public interface IPaymentLookupService {
    List<PaymentSettlementView> findUnsettledCapturedPayments(UUID merchantId);

    void markSettled(List<UUID> settledPaymentIds);
}
