package com.myspace.payment_gateway.vault_service.service.impl;

import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorRequest;
import com.myspace.payment_gateway.commonlib.dto.PaymentProcessorResponse;
import com.myspace.payment_gateway.commonlib.entity.Money;
import com.myspace.payment_gateway.commonlib.enums.CardBrand;
import com.myspace.payment_gateway.commonlib.exceptions.ResourceNotFoundException;
import com.myspace.payment_gateway.commonlib.util.RandomizerUtil;
import com.myspace.payment_gateway.vault_service.config.VaultEncryptionConfig;
import com.myspace.payment_gateway.vault_service.dto.request.TokenizeRequest;
import com.myspace.payment_gateway.vault_service.dto.response.TokenizeResponse;
import com.myspace.payment_gateway.vault_service.entity.CardToken;
import com.myspace.payment_gateway.vault_service.entity.VaultCard;
import com.myspace.payment_gateway.vault_service.processor.CardPaymentProcessor;
import com.myspace.payment_gateway.vault_service.repository.CardTokenRepository;
import com.myspace.payment_gateway.vault_service.repository.VaultCardRepository;
import com.myspace.payment_gateway.vault_service.service.IVaultService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class VaultService implements IVaultService {

    private final VaultCardRepository vaultCardRepository;
    private final CardTokenRepository cardTokenRepository;
    private final BytesEncryptor dekEncryptor;
    private final CardPaymentProcessor cardPaymentProcessor;

    @Override
    @Transactional
    public TokenizeResponse tokenize(UUID merchantId, TokenizeRequest tokenizeRequest) {
        String lastFour = tokenizeRequest.pan().substring(tokenizeRequest.pan().length() - 4);
        String bin = tokenizeRequest.pan().substring(0, 6);
        CardBrand cardBrand = detectBrand(tokenizeRequest.pan());

        byte[] dek = KeyGenerators.secureRandom(32).generateKey();
        byte[] encryptedPan = VaultEncryptionConfig.panEncryptor(dek)
                .encrypt(tokenizeRequest.pan().getBytes(StandardCharsets.UTF_8));

        byte[] encryptedDec = dekEncryptor.encrypt(dek);

        VaultCard vaultCard = VaultCard.builder()
                .lastFour(lastFour)
                .bin(bin)
                .encryptedPan(encryptedPan)
                .encryptedDek(encryptedDec)
                .brand(cardBrand)
                .expiryMonth(tokenizeRequest.expiryMonth())
                .expiryYear(tokenizeRequest.expiryYear())
                .cardHolderName(tokenizeRequest.cardHolderName())
                .build();
        vaultCard = vaultCardRepository.save(vaultCard);

        String randomToken = RandomizerUtil.randomBase64(32);

        CardToken cardToken = CardToken.builder()
                .token(randomToken)
                .vaultCard(vaultCard)
                .merchantId(merchantId)
                .customerId(tokenizeRequest.customerId())
                .build();

        cardTokenRepository.save(cardToken);

        return new TokenizeResponse(
                randomToken,
                lastFour,
                cardBrand,
                tokenizeRequest.expiryMonth(),
                tokenizeRequest.expiryYear()
        );
    }

    @Override
    public PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails) {
        CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtNull(token)
                .orElseThrow(() -> new ResourceNotFoundException("CARD_TOKEN_NULL", "Invalid card token " + token));
        VaultCard vaultCard = cardToken.getVaultCard();
        byte[] panBytes = null;

        try {
            byte[] dek = dekEncryptor.decrypt(vaultCard.getEncryptedDek());
            panBytes = VaultEncryptionConfig.panEncryptor(dek).decrypt(vaultCard.getEncryptedPan());
            String pan = new String(panBytes, StandardCharsets.UTF_8);
            Integer expiryMonth = vaultCard.getExpiryMonth();
            Integer expiryYear = vaultCard.getExpiryYear();
            String expiry = expiryMonth + "/" + expiryYear;

            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.card(
                    paymentId,
                    pan,
                    expiry,
                    amount,
                    methodDetails
            );
            return cardPaymentProcessor.charge(paymentProcessorRequest).get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            return new PaymentProcessorResponse.Failure("VAULT_CHARGE_FAILED", e.getMessage());
        } finally {
            if (panBytes != null) {
                Arrays.fill(panBytes, (byte) 0);
            }
        }
    }

    private CardBrand detectBrand(String pan) {
        if (pan.startsWith("4")) return CardBrand.VISA;
        if (pan.startsWith("5") || pan.startsWith("2")) return CardBrand.MASTERCARD;
        if (pan.startsWith("37") || pan.startsWith("34")) return CardBrand.AMEX;
        return CardBrand.RUPAY;
    }
}
