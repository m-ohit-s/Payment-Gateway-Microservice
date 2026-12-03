package com.myspace.payment_gateway.payment_service.config;


import com.myspace.payment_gateway.commonlib.enums.PaymentMethod;
import com.myspace.payment_gateway.payment_service.processor.PaymentProcessor;
import com.myspace.payment_gateway.payment_service.processor.strategy.NetBankingPaymentProcessor;
import com.myspace.payment_gateway.payment_service.processor.strategy.UpiPaymentProcessor;
import com.myspace.payment_gateway.payment_service.processor.strategy.WalletPaymentProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentProcessorConfig {

    @Bean
    public Map<PaymentMethod, PaymentProcessor> paymentProcessors() {
        return Map.of(
            PaymentMethod.WALLET, new WalletPaymentProcessor(),
            PaymentMethod.NET_BANKING, new NetBankingPaymentProcessor(),
            PaymentMethod.UPI, new UpiPaymentProcessor()
        );
    }
}
