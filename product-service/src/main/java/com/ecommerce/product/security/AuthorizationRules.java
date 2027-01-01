/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.http.HttpMethod
 *  org.springframework.security.authorization.AuthenticatedAuthorizationManager
 *  org.springframework.security.authorization.AuthorityAuthorizationManager
 *  org.springframework.security.authorization.AuthorizationManager
 *  org.springframework.security.authorization.AuthorizationManagers
 *  org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer$AuthorizationManagerRequestMatcherRegistry
 *  org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer$AuthorizedUrl
 */
package com.ecommerce.product.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthenticatedAuthorizationManager;
import org.springframework.security.authorization.AuthorityAuthorizationManager;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationManagers;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

public final class AuthorizationRules {
    private AuthorizationRules() {
    }

    public static void configureApiProductsRules(AuthorizeHttpRequestsConfigurer.AuthorizationManagerRequestMatcherRegistry auth) {
        ((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)auth.requestMatchers(HttpMethod.GET, new String[]{"/api/products/**"})).permitAll().requestMatchers(HttpMethod.POST, new String[]{"/api/products/**"})).access(AuthorizationManagers.allOf((AuthorizationManager[])new AuthorizationManager[]{AuthorityAuthorizationManager.hasRole((String)"A"), AuthenticatedAuthorizationManager.authenticated()})).requestMatchers(HttpMethod.PUT, new String[]{"/api/products/**"})).access(AuthorizationManagers.allOf((AuthorizationManager[])new AuthorizationManager[]{AuthorityAuthorizationManager.hasRole((String)"A"), AuthenticatedAuthorizationManager.authenticated()})).requestMatchers(HttpMethod.DELETE, new String[]{"/api/products/**"})).access(AuthorizationManagers.allOf((AuthorizationManager[])new AuthorizationManager[]{AuthorityAuthorizationManager.hasRole((String)"A"), AuthenticatedAuthorizationManager.authenticated()}));
    }

    public static void configureApiCategoriesRules(AuthorizeHttpRequestsConfigurer.AuthorizationManagerRequestMatcherRegistry auth) {
        ((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)auth.requestMatchers(HttpMethod.GET, new String[]{"/api/categories/**"})).permitAll().requestMatchers(HttpMethod.POST, new String[]{"/api/categories/**"})).access(AuthorizationManagers.allOf((AuthorizationManager[])new AuthorizationManager[]{AuthorityAuthorizationManager.hasRole((String)"A"), AuthenticatedAuthorizationManager.authenticated()})).requestMatchers(HttpMethod.PUT, new String[]{"/api/categories/**"})).access(AuthorizationManagers.allOf((AuthorizationManager[])new AuthorizationManager[]{AuthorityAuthorizationManager.hasRole((String)"A"), AuthenticatedAuthorizationManager.authenticated()})).requestMatchers(HttpMethod.DELETE, new String[]{"/api/categories/**"})).access(AuthorizationManagers.allOf((AuthorizationManager[])new AuthorizationManager[]{AuthorityAuthorizationManager.hasRole((String)"A"), AuthenticatedAuthorizationManager.authenticated()}));
    }
}

