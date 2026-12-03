package com.myspace.payment_gateway.operations_service.settlement;

import com.myspace.payment_gateway.commonlib.dto.PaymentSettlementView;
import com.myspace.payment_gateway.commonlib.dto.SettlementBankDetails;
import com.myspace.payment_gateway.commonlib.entity.Money;
import com.myspace.payment_gateway.commonlib.enums.EventAggregateType;
import com.myspace.payment_gateway.commonlib.enums.SettlementStatus;
import com.myspace.payment_gateway.commonlib.exceptions.ResourceNotFoundException;
import com.myspace.payment_gateway.operations_service.entity.Settlement;
import com.myspace.payment_gateway.operations_service.entity.SettlementPayment;
import com.myspace.payment_gateway.operations_service.entity.SettlementPaymentId;
import com.myspace.payment_gateway.operations_service.outbox.OutboxEventPublisher;
import com.myspace.payment_gateway.operations_service.repository.SettlementPaymentRepository;
import com.myspace.payment_gateway.operations_service.repository.SettlementRepository;
import com.myspace.payment_gateway.operations_service.settlement.dto.BankTransferResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class SettlementTransactionExecutor {
    private final SettlementRepository settlementRepository;
    private final SettlementPaymentRepository settlementPaymentRepository;
    private final IBankTransferProcessor bankTransferProcessor;
    private static final double FEE_RATE = 0.02;
    private static final double GST_RATE = 0.18;
    private final OutboxEventPublisher outboxEventPublisher;
    private final SettlementIntegrationGateway settlementIntegrationGateway;

    public void processForMerchant(UUID merchantId, LocalDate settlementDate) {
        List<PaymentSettlementView> unsettledPayments = settlementIntegrationGateway.getUnsettledCapturedPayments(merchantId);
        if (unsettledPayments.isEmpty()) return;

        log.info("Processing unsettled payments for merchant : {}, date: {}", merchantId, settlementDate);
        Integer grossAmount = unsettledPayments.stream()
                .map(PaymentSettlementView::amountUnits)
                .reduce(Integer::sum)
                .orElse(0);

        Money gross = Money.of(grossAmount, unsettledPayments.getFirst().currency());

        int fee = Math.toIntExact(Math.round(gross.getAmountUnits() * FEE_RATE));
        int gst = Math.toIntExact(Math.round(fee * GST_RATE));
        Money feeMoney = Money.of(fee, gross.getCurrency());
        Money gstMoney = Money.of(gst, gross.getCurrency());
        Money netMoney = gross
                .subtract(feeMoney)
                .subtract(gstMoney);
        Settlement settlement = Settlement.builder()
                .merchantId(merchantId)
                .grossAmount(gross)
                .feeAmount(feeMoney)
                .taxAmount(gstMoney)
                .netAmount(netMoney)
                .bankReference("Random Bank Reference")
                .status(SettlementStatus.INITIATED)
                .build();
        settlement = settlementRepository.save(settlement);
        List<SettlementPayment> links = new ArrayList<>();
        try {
            for (PaymentSettlementView payment : unsettledPayments) {
                links.add(SettlementPayment.builder()
                        .id(new SettlementPaymentId(settlement.getId(), payment.paymentId()))
                        .settlement(settlement)
                        .build()
                );
            }
            settlementPaymentRepository.saveAll(links);

            SettlementBankDetails bankDetails = settlementIntegrationGateway.getSettlementBankDetails(merchantId);
            // call the bank transfer service to transfer amount to merchant's bank
            BankTransferResult result = bankTransferProcessor.initiate(settlement.getId(), merchantId, netMoney, bankDetails.accountNumber(), bankDetails.ifsc());

            settlement.setStatus(SettlementStatus.TRANSFER_PENDING);
            settlement.setBankReference(result.registrationRef());
            settlementRepository.save(settlement);
        } catch (Exception e) {
            log.error("Settlement failed for settlementId : {}, error : {}, date: {}", settlement.getId(), e.getMessage(), settlementDate);
            settlement.setStatus(SettlementStatus.FAILED);
            settlementRepository.save(settlement);
        }
    }


    public void resolveTransfer(UUID settlementId, String errorCode, String errorDescription) {
        Settlement settlement = settlementRepository.findById(settlementId).orElseThrow(
                () -> new ResourceNotFoundException("SETTLEMENT", settlementId)
        );
        if (!settlement.getStatus().equals(SettlementStatus.TRANSFER_PENDING)) {
            log.info("Settlement resolved for settlement : {}", settlement.getId());
            return;
        }
        if (errorCode == null) {
            settlement.setStatus(SettlementStatus.PROCESSED);
            settlement.setProcessedAt(LocalDateTime.now());
            settlementRepository.save(settlement);

            List<SettlementPayment> settlementPayments = settlementPaymentRepository.findBySettlement(settlement);
            List<UUID> paymentIds = settlementPayments.stream()
                    .map(SettlementPayment::getId)
                    .map(SettlementPaymentId::getPaymentId)
                    .toList();
            settlementIntegrationGateway.markPaymentSettled(paymentIds);

            log.info("Settlement processed for settlement : {}", settlement.getId());
            outboxEventPublisher.publish(
                    EventAggregateType.SETTLEMENT,
                    settlementId,
                    "SETTLEMENT_PROCESSED",
                    Map.of(
                            "settlementId", settlementId,
                            "merchantId", settlement.getMerchantId(),
                            "amount", settlement.getNetAmount().getAmountUnits(),
                            "status", settlement.getStatus().name(),
                            "currency", settlement.getNetAmount().getCurrency()
                    )
            );
        } else {
            settlement.setStatus(SettlementStatus.FAILED);
            // TODO: Mark payment state machine to Failed Payment Settlement
            settlement.setFailureReason(errorCode + " : " + errorDescription);
            settlementRepository.save(settlement);
            log.warn("Settlement failed for settlement : {}", settlement.getId());
            outboxEventPublisher.publish(
                    EventAggregateType.SETTLEMENT,
                    settlementId,
                    "SETTLEMENT_FAILED",
                    Map.of(
                            "settlementId", settlementId,
                            "merchantId", settlement.getMerchantId(),
                            "amount", settlement.getNetAmount().getAmountUnits(),
                            "status", settlement.getStatus().name(),
                            "currency", settlement.getNetAmount().getCurrency()
                    )
            );
        }

    }

}
