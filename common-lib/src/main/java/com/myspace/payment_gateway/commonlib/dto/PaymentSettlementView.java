package com.myspace.payment_gateway.commonlib.dto;

import java.util.UUID;

public record PaymentSettlementView (
        UUID paymentId,
        int amountUnits,
        int refundedAmountUnits,
        String currency
) {
}
