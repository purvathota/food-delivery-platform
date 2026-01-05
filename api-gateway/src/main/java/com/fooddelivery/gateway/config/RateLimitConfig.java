package com.fooddelivery.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Configuration
public class RateLimitConfig {

    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // Rate limit by User ID if authenticated, or IP if not
            return Mono.just(exchange.getRequest().getHeaders().getFirst("X-User-Id") != null
                    ? Objects.requireNonNull(exchange.getRequest().getHeaders().getFirst("X-User-Id"))
                    : Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getAddress().getHostAddress());
        };
    }

    @Bean
    public KeyResolver ipKeyResolver() {
        // Simple IP-based rate limiting
        return exchange -> Mono
                .just(Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getAddress().getHostAddress());
    }
}
