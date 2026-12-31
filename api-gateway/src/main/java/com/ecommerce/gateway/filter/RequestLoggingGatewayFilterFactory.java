
package com.ecommerce.gateway.filter;

// Imports
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class RequestLoggingGatewayFilterFactory
        extends AbstractGatewayFilterFactory<RequestLoggingGatewayFilterFactory.Config> {

    private static final Logger log =
            LoggerFactory.getLogger(RequestLoggingGatewayFilterFactory.class);

    // Constructor
    public RequestLoggingGatewayFilterFactory() {
        super(Config.class);
    }

    // Apply method
    @Override
    public GatewayFilter apply(Config config) {

        return (exchange, chain) -> {

            // Get incoming request
            ServerHttpRequest request = exchange.getRequest();

            // Record start time
            long startTime = System.currentTimeMillis();

            // Before forwarding request
            log.info("Incoming Request");
            log.info("Method: {}", request.getMethod());
            log.info("Path: {}", request.getURI().getPath());

            // Forward request to next filter / destination service
            return chain.filter(exchange)

                    // After response processing
                    .doFinally(signalType -> {

                        long executionTime =
                                System.currentTimeMillis() - startTime;

                        log.info("Response Received");
                        log.info("Status: {}",
                                exchange.getResponse().getStatusCode());

                        log.info("Execution Time: {} ms",
                                executionTime);
                    });
        };
    }

    // Configuration class
    public static class Config {

    }
}
