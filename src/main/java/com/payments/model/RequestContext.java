package com.payments.model;

/**
 * Thread-safe, request-scoped holder for the validation result.
 *
 * <p>Lifecycle:</p>
 * <ol>
 *   <li>SET by {@code ValidationFilter} after calling external validation</li>
 *   <li>READ by any OutPort adaptor that needs the processor type</li>
 *   <li>CLEARED by {@code ValidationFilter} in the finally block</li>
 * </ol>
 *
 * <p>This uses ThreadLocal, which is safe for servlet-based Spring Boot
 * (one thread per request). If you migrate to reactive/virtual threads,
 * replace with a request-scoped bean.</p>
 */
public final class RequestContext {

    private static final ThreadLocal<ValidationResult> HOLDER = new ThreadLocal<>();

    private RequestContext() {
        // utility class
    }

    public static void set(ValidationResult result) {
        HOLDER.set(result);
    }

    public static ValidationResult get() {
        return HOLDER.get();
    }

    /**
     * Returns the processor type determined by the external validation service,
     * or null if no validation result is present.
     */
    public static String getProcessorType() {
        ValidationResult result = HOLDER.get();
        return result != null ? result.processorType() : null;
    }

    /**
     * MUST be called in a finally block to prevent ThreadLocal leaks
     * (especially important with thread pools).
     */
    public static void clear() {
        HOLDER.remove();
    }
}
