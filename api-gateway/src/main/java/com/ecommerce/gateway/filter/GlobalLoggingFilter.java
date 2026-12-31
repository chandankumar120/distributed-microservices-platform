
package com.ecommerce.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class GlobalLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalLoggingFilter.class);

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();

        long startTime = System.currentTimeMillis();

        log.info("Incoming Request");
        log.info("Method: {}", request.getMethod());
        log.info("Path: {}", request.getURI().getPath());

        return chain.filter(exchange)
                .doFinally(signalType -> {

                    long executionTime =
                            System.currentTimeMillis() - startTime;

                    log.info("Response Status: {}",
                            exchange.getResponse().getStatusCode());

                    log.info("Execution Time: {} ms",
                            executionTime);
                });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
