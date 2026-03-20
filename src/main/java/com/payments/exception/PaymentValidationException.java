package com.payments.exception;

/**
 * Thrown when the external validation service rejects the payment request.
 */
public class PaymentValidationException extends RuntimeException {

    public PaymentValidationException(String reason) {
        super("Payment validation failed: " + reason);
    }
}
