package com.payments.filter;

import com.payments.exception.PaymentValidationException;
import com.payments.model.RequestContext;
import com.payments.model.ValidationResult;
import com.payments.validation.PaymentValidationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Servlet filter that runs BEFORE controllers.
 *
 * <p>Responsibilities:</p>
 * <ol>
 *   <li>Calls the external validation service</li>
 *   <li>If invalid → rejects the request with 400</li>
 *   <li>If valid → stores the {@link ValidationResult} (including
 *       processor type) in {@link RequestContext} for downstream use</li>
 *   <li>ALWAYS clears the ThreadLocal in the finally block</li>
 * </ol>
 *
 * <p>Thread safety: Each request gets its own thread (servlet model),
 * and we clear the ThreadLocal on every exit path.</p>
 */
@Component
public class ValidationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ValidationFilter.class);

    private final PaymentValidationService validationService;

    public ValidationFilter(PaymentValidationService validationService) {
        this.validationService = validationService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // 1. Call external validation service
            ValidationResult result = validationService.validate(request);

            // 2. Reject if invalid
            if (!result.valid()) {
                log.warn("Payment validation failed: {}", result.rejectionReason());
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json");
                response.getWriter().write(
                        """
                        {"error": "VALIDATION_FAILED", "message": "%s"}
                        """.formatted(result.rejectionReason()));
                return; // short-circuit — don't call downstream
            }

            // 3. Store for downstream (services, outport adaptors)
            RequestContext.set(result);
            log.debug("Validation passed. Processor: {}", result.processorType());

            // 4. Continue the filter chain → controller → service → outport
            filterChain.doFilter(request, response);

        } finally {
            // 5. ALWAYS clean up — prevents ThreadLocal leaks in thread pools
            RequestContext.clear();
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Only filter payment API paths — skip actuator, health, etc.
        String path = request.getRequestURI();
        return !path.startsWith("/api/payments");
    }
}
