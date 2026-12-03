package com.myspace.payment_gateway.merchant_service.service.impls;


import com.myspace.payment_gateway.commonlib.enums.MerchantStatus;
import com.myspace.payment_gateway.commonlib.exceptions.ResourceNotFoundException;
import com.myspace.payment_gateway.merchant_service.dto.request.MerchantActivateRequest;
import com.myspace.payment_gateway.merchant_service.dto.response.MerchantActivateResponse;
import com.myspace.payment_gateway.merchant_service.entity.Merchant;
import com.myspace.payment_gateway.merchant_service.repository.MerchantRepository;
import com.myspace.payment_gateway.merchant_service.service.IMerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MerchantService implements IMerchantService {

    private final MerchantRepository merchantRepository;

    @Override
    public MerchantActivateResponse activateMerchant(UUID merchantId, MerchantActivateRequest merchantActivateRequest) {
        Merchant merchant = merchantRepository.findById(merchantId).orElseThrow(
                () -> new ResourceNotFoundException("MERCHANT", merchantId)
        );
        merchant.setPanId(merchantActivateRequest.panId());
        merchant.setGstId(merchantActivateRequest.gstId());
        merchant.setSettlementBankAccount(merchantActivateRequest.settlementBankAccount());
        merchant.setSettlementBankAccountHolderName(merchantActivateRequest.settlementBankAccountHolderName());
        merchant.setSettlementBankIfsc(merchantActivateRequest.settlementBankIfsc());
        merchant.setMerchantStatus(MerchantStatus.ACTIVE);

        merchant = merchantRepository.save(merchant);
        return new MerchantActivateResponse(merchant.getMerchantStatus());
    }
}
