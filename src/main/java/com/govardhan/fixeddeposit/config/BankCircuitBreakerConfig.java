package com.govardhan.fixeddeposit.config;

import com.govardhan.fixeddeposit.connector.BankConnector;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;

@Configuration
public class BankCircuitBreakerConfig {
    private static final Logger log = LoggerFactory.getLogger(BankCircuitBreakerConfig.class);
    @Bean
    public CircuitBreaker bankCircuitBreaker(
            @Value("${circuit-breaker.failure-threshold}")int failureThreshold,
            @Value("${circuit-breaker.wait-duration-seconds}")int waitDurationSeconds
    ){
        CircuitBreakerConfig config = CircuitBreakerConfig.custom().slidingWindowType(
                CircuitBreakerConfig.SlidingWindowType.COUNT_BASED
        ).slidingWindowSize(failureThreshold)
                .minimumNumberOfCalls(failureThreshold)
                .failureRateThreshold(100)
                .waitDurationInOpenState(Duration.ofSeconds(waitDurationSeconds))
                .permittedNumberOfCallsInHalfOpenState(1)
                .recordException(this::isBankFailure)
                .ignoreException(e -> !isBankFailure(e))
                .build();

        CircuitBreaker circuitBreaker = CircuitBreaker.of("fake-bank",config);
        circuitBreaker.getEventPublisher().onStateTransition(event ->
                log.info("Circuit Breaker transition : {}",event.getStateTransition()))
                .onCallNotPermitted(event ->  log.warn("Bank call blocked by circuit breaker"))
                .onError(event -> log.warn("Bank call failure recorded"));

        return circuitBreaker;

    }

    private boolean isBankFailure(Throwable e){
        if (e instanceof RestClientResponseException response){
            return response.getStatusCode().value() == 503;
        }
        return BankConnector.isTimeout(e);
    }

}
