package com.myspace.payment_gateway.commonlib.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import zipkin2.reporter.BytesMessageSender;
import zipkin2.reporter.urlconnection.URLConnectionSender;

@AutoConfiguration
public class ZipkinConfig {
    @Bean
    public BytesMessageSender zipkinSender(@Value("${management.zipkin.tracing.endpoing}") String endpoint) {
        return URLConnectionSender.create(endpoint);
    }
}
