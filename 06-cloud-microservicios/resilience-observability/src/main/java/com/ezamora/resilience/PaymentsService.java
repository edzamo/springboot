package com.ezamora.resilience;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.time.Duration;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
public class PaymentsService {

    private final PaymentsClient client;
    private final CircuitBreaker breaker;

    public PaymentsService(PaymentsClient client) {
        this.client = client;
        this.breaker = CircuitBreaker.of("payments", CircuitBreakerConfig.custom()
            .slidingWindowSize(4)                         // mira las últimas 4 llamadas
            .minimumNumberOfCalls(4)                      // no decide antes de tener 4
            .failureRateThreshold(50)                     // abre si ≥ 50 % fallan
            .waitDurationInOpenState(Duration.ofSeconds(30))
            .build());
    }

    /** (2) Reintento con backoff: 3 reintentos, 10 ms, 20 ms, 40 ms. SOLO para operaciones idempotentes. */
    @Retryable(maxRetries = 3, delay = 10, multiplier = 2)
    public String chargeWithRetry() {
        return client.charge();
    }

    /** (3) Circuit breaker + fallback: si el servicio está caído, falla rápido y degrada con gracia. */
    public String chargeProtected() {
        try {
            return breaker.executeSupplier(client::charge);
        } catch (CallNotPermittedException open) {
            return "PENDING (circuito abierto)";          // ni siquiera se llamó al servicio
        } catch (RuntimeException failure) {
            return "PENDING (fallo: " + failure.getClass().getSimpleName() + ")";
        }
    }

    public CircuitBreaker.State breakerState() { return breaker.getState(); }
}
