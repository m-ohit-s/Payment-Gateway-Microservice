package com.myspace.payment_gateway.merchant_service.controller;

import com.myspace.payment_gateway.commonlib.dto.SettlementBankDetails;
import com.myspace.payment_gateway.commonlib.dto.WebhookTarget;
import com.myspace.payment_gateway.merchant_service.api.IMerchantLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/merchants")
@RequiredArgsConstructor
public class InternalMerchantController {

    private final IMerchantLookupService merchantLookupService;

    @GetMapping("/{merchantId}/webhook-targets")
    List<WebhookTarget> getActiveConfigsForEvent(@PathVariable("merchantId") UUID merchantId, @RequestParam String eventType) {
        return merchantLookupService.getActiveConfigsForEvent(merchantId, eventType);
    }

    @GetMapping("active-ids")
    List<UUID> listActiveMerchantIds() {
        return merchantLookupService.listAllActiveMerchants();
    }

    @GetMapping("/{merchantId}/settlement-bank-details")
    SettlementBankDetails getSettlementBankDetails(@PathVariable("merchantId") UUID merchantId) {
        return merchantLookupService.getSettlementBankDetails(merchantId);
    }
}
