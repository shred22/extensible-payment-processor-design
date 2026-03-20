package com.payments.validation;

import com.payments.model.ValidationResult;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Dummy implementation for local development and testing.
 *
 * <p>Simulates the external validation service by returning hardcoded
 * results based on a request header. This lets you test the full
 * pipeline without standing up the real validation service.</p>
 *
 * <h3>Usage:</h3>
 * <pre>
 * # Default — routes to STRIPE
 * curl -X POST http://localhost:8080/api/payments/sale \
 *   -H "Content-Type: application/json" \
 *   -d '{"merchantId":"m1","cardToken":"tok_visa","amountInCents":5000,"currency":"USD","orderId":"ord-1"}'
 *
 * # Force a specific processor
 * curl -X POST http://localhost:8080/api/payments/sale \
 *   -H "Content-Type: application/json" \
 *   -H "X-Processor-Override: PAYPAL" \
 *   -d '{"merchantId":"m1","cardToken":"tok_visa","amountInCents":5000,"currency":"USD","orderId":"ord-1"}'
 *
 * # Simulate validation failure
 * curl -X POST http://localhost:8080/api/payments/sale \
 *   -H "Content-Type: application/json" \
 *   -H "X-Simulate-Reject: true" \
 *   -d '{"merchantId":"m1","cardToken":"tok_visa","amountInCents":5000,"currency":"USD","orderId":"ord-1"}'
 * </pre>
 *
 * <p>Replace this with a real implementation that calls your external
 * validation microservice via REST/gRPC.</p>
 */
@Service
public class DummyPaymentValidationService implements PaymentValidationService {

    private static final Logger log = LoggerFactory.getLogger(DummyPaymentValidationService.class);

    private static final String HEADER_PROCESSOR_OVERRIDE = "X-Processor-Override";
    private static final String HEADER_SIMULATE_REJECT    = "X-Simulate-Reject";

    @Override
    public ValidationResult validate(HttpServletRequest request) {

        // 1. Simulate rejection
        if ("true".equalsIgnoreCase(request.getHeader(HEADER_SIMULATE_REJECT))) {
            log.info("Dummy validation: simulating rejection");
            return new ValidationResult(false, null, "Simulated rejection for testing");
        }

        // 2. Allow processor override via header
        String override = request.getHeader(HEADER_PROCESSOR_OVERRIDE);
        if (override != null && !override.isBlank()) {
            log.info("Dummy validation: processor override to {}", override);
            return new ValidationResult(true, override.toUpperCase(), null);
        }

        // 3. Default: route to STRIPE
        log.info("Dummy validation: returning default processor STRIPE");
        return new ValidationResult(true, "STRIPE", null);
    }
}
