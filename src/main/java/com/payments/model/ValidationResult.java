package com.payments.model;

/**
 * Returned by the external Validation Service.
 *
 * <p>The external service performs all routing logic and returns
 * exactly one processor type that must handle the request.
 * No further resolution or fallback happens on our side.</p>
 *
 * @param valid           whether the payment request passed validation
 * @param processorType   the single processor to use (e.g., "STRIPE")
 * @param rejectionReason populated only when valid=false
 */
public record ValidationResult(
        boolean valid,
        String processorType,
        String rejectionReason
) {}
