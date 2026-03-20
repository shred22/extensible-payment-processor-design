package com.payments.validation;

import com.payments.model.ValidationResult;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Calls the external validation service to validate the payment request
 * and determine which processor(s) should handle it.
 *
 * <p>The implementation would typically make an HTTP/gRPC call to your
 * external validation microservice.</p>
 */
public interface PaymentValidationService {

    /**
     * Validates the incoming payment request.
     *
     * @param request the raw HTTP request (headers, body, etc.)
     * @return validation result with processor type(s)
     */
    ValidationResult validate(HttpServletRequest request);
}
