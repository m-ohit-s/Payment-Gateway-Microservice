package com.myspace.payment_gateway.merchant_service.api;

import com.myspace.payment_gateway.commonlib.dto.SettlementBankDetails;
import com.myspace.payment_gateway.commonlib.dto.WebhookTarget;

import java.util.List;
import java.util.UUID;

public interface IMerchantLookupService {
    List<WebhookTarget> getActiveConfigsForEvent(UUID merchantId, String eventType);

    List<UUID> listAllActiveMerchants();

    SettlementBankDetails getSettlementBankDetails(UUID merchantId);
}
