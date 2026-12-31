package com.ecommerce.user.security;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private final String expectedApiKey;
    private final HandlerExceptionResolver resolver;

    public ApiKeyAuthFilter(@Value("${security.api-key}") String expectedApiKey,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.expectedApiKey = expectedApiKey;
        this.resolver = resolver;
    }

    private boolean shouldFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/api/auth/login") || path.startsWith("/api/users/register") || path.startsWith("/api/auth/refresh");
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !shouldFilter(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            if (authentication != null && authentication.isAuthenticated()) {
            } else {
                String requestApiKey = request.getHeader("X-API-KEY");
                if (requestApiKey != null && expectedApiKey.equals(requestApiKey)) {
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            "0", null, List.of(() -> "ROLE_GUEST"));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or missing X-API-KEY header.");
                }
            }
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            resolver.resolveException(request, response, e, e);
        }
    }
}