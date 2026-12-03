package com.myspace.payment_gateway.commonlib.audit;

import com.myspace.payment_gateway.commonlib.context.MerchantContext;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@AutoConfiguration
@EnableJpaAuditing(auditorAwareRef = "auditorAwareService")
public class SharedAuditAutoConfiguration {
    @Bean("auditorAwareService")
    public AuditorAware<String> auditorAwareService(MerchantContext merchantContext) {
        return new AuditorAwareService(merchantContext);
    }
}
