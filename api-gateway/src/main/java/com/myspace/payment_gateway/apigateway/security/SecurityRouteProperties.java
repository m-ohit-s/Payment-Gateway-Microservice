package com.myspace.payment_gateway.apigateway.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Getter
@Setter
@ConfigurationProperties("app.security")
public class SecurityRouteProperties {
    List<String> publicRoutes = List.of();
    List<String> apiKeyRoutes = List.of();
    List<String> jwtRoutes = List.of();
}
