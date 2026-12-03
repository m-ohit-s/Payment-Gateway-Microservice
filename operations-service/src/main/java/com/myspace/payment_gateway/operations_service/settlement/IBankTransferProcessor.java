package com.myspace.payment_gateway.operations_service.settlement;

import com.myspace.payment_gateway.operations_service.settlement.dto.BankTransferResult;
import com.myspace.payment_gateway.commonlib.entity.Money;

import java.util.UUID;

public interface IBankTransferProcessor {
    BankTransferResult initiate(UUID settlementId, UUID merchantId, Money amount, String bankAccount, String ifsc);
}
