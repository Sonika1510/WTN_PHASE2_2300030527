package com.example.studentmanagement.course.resilience;

import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import java.time.Duration;
import java.util.function.Supplier;

public final class RemoteCallExecutor {
    private static final CircuitBreakerConfig CIRCUIT_CONFIG = CircuitBreakerConfig.custom()
            .slidingWindowSize(8)
            .minimumNumberOfCalls(4)
            .failureRateThreshold(50)
            .waitDurationInOpenState(Duration.ofSeconds(5))
            .ignoreExceptions(FeignException.NotFound.class)
            .build();
    private static final RetryConfig RETRY_CONFIG = RetryConfig.custom()
            .maxAttempts(3)
            .waitDuration(Duration.ofMillis(100))
            .retryOnException(exception -> exception instanceof RetryableException
                    || exception instanceof FeignException feignException
                    && (feignException.status() == 408 || feignException.status() >= 500))
            .build();
    private static final CircuitBreaker CIRCUIT_BREAKER =
            CircuitBreaker.of("student-service", CIRCUIT_CONFIG);
    private static final Retry RETRY = Retry.of("student-service-read", RETRY_CONFIG);

    private RemoteCallExecutor() {
    }

    public static <T> T executeStudentRead(Supplier<T> request) {
        return CircuitBreaker.decorateSupplier(
                CIRCUIT_BREAKER, Retry.decorateSupplier(RETRY, request)).get();
    }
}
