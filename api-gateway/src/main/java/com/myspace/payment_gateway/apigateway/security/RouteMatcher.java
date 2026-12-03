package com.myspace.payment_gateway.apigateway.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

@Component
@RequiredArgsConstructor
public class RouteMatcher {

    private final SecurityRouteProperties securityRouteProperties;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    public boolean isPublic(String path) {
        return securityRouteProperties.getPublicRoutes().stream()
                .anyMatch(pattern -> antPathMatcher.match(pattern, path));
    }

    public boolean isJwtRoute(String path) {
        return securityRouteProperties.getJwtRoutes().stream()
                .anyMatch(pattern -> antPathMatcher.match(pattern, path));
    }

    public boolean isApiKeyRoute(String path) {
        return securityRouteProperties.getApiKeyRoutes().stream()
                .anyMatch(pattern -> antPathMatcher.match(pattern, path));
    }
}
