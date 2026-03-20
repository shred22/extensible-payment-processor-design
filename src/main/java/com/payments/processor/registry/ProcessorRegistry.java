package com.payments.processor.registry;

import com.payments.annotation.ProcessorQualifier;
import com.payments.exception.OperationNotSupportedException;
import com.payments.exception.ProcessorNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Central registry that auto-discovers all payment processor beans at startup.
 *
 * <p><b>How it works:</b></p>
 * <ol>
 *   <li>On construction, scans the Spring context for all beans annotated
 *       with {@link ProcessorQualifier}.</li>
 *   <li>Builds an immutable map: processorType → bean instance.</li>
 *   <li>At runtime, outport adaptors call {@link #getProcessor(String, Class)}
 *       to resolve the correct bean cast to the operation interface.</li>
 * </ol>
 *
 * <p><b>Thread safety:</b> The internal map is built once at startup and
 * stored in an unmodifiable map. All reads are safe across threads.</p>
 *
 * <p><b>Open/Closed:</b> Adding a new processor bean with
 * {@code @ProcessorQualifier("NEW_TYPE")} is automatically picked up
 * on the next application restart. No changes to this class needed.</p>
 */
@Component
public class ProcessorRegistry {

    private static final Logger log = LoggerFactory.getLogger(ProcessorRegistry.class);

    // Immutable after construction — thread-safe for concurrent reads
    private final Map<String, Object> processors;

    /**
     * Constructor injection: Spring provides the ApplicationContext,
     * we scan it once for all @ProcessorQualifier beans.
     */
    public ProcessorRegistry(ApplicationContext applicationContext) {

        Map<String, Object> discovered = new HashMap<>();

        // Find every bean whose CLASS is annotated with @ProcessorQualifier
        Map<String, Object> beans = applicationContext
                .getBeansWithAnnotation(ProcessorQualifier.class);

        for (Map.Entry<String, Object> entry : beans.entrySet()) {
            Object bean = entry.getValue();
            ProcessorQualifier qualifier = bean.getClass()
                    .getAnnotation(ProcessorQualifier.class);

            if (qualifier == null) {
                // Might happen with CGLIB proxies — check superclass
                qualifier = bean.getClass().getSuperclass()
                        .getAnnotation(ProcessorQualifier.class);
            }

            if (qualifier != null) {
                String type = qualifier.value().toUpperCase();

                if (discovered.containsKey(type)) {
                    throw new IllegalStateException(
                            "Duplicate processor type '%s' registered by both %s and %s"
                                    .formatted(type,
                                            discovered.get(type).getClass().getSimpleName(),
                                            bean.getClass().getSimpleName()));
                }

                discovered.put(type, bean);
                log.info("Registered payment processor: {} → {}",
                        type, bean.getClass().getSimpleName());
            }
        }

        this.processors = Collections.unmodifiableMap(discovered);
        log.info("ProcessorRegistry initialized with {} processor(s): {}",
                processors.size(), processors.keySet());
    }

    // ─────────────────────────────────────────────────────────────
    //  Public API
    // ─────────────────────────────────────────────────────────────

    /**
     * Resolves a processor by type and casts to the requested operation interface.
     *
     * @param processorType the type string (e.g., "STRIPE")
     * @param operationType the operation interface class (e.g., SaleProcessor.class)
     * @return the processor cast to the requested interface
     * @throws ProcessorNotFoundException    if no bean exists for the type
     * @throws OperationNotSupportedException if the bean doesn't implement the interface
     */
    public <T> T getProcessor(String processorType, Class<T> operationType) {

        if (processorType == null || processorType.isBlank()) {
            throw new ProcessorNotFoundException("No processor type provided (null or blank)");
        }

        String normalizedType = processorType.toUpperCase();

        Object processor = processors.get(normalizedType);
        if (processor == null) {
            throw new ProcessorNotFoundException(normalizedType);
        }

        if (!operationType.isInstance(processor)) {
            throw new OperationNotSupportedException(
                    normalizedType, operationType.getSimpleName());
        }

        return operationType.cast(processor);
    }

    /**
     * Check if a specific processor type is registered (useful for health checks).
     */
    public boolean isRegistered(String processorType) {
        return processors.containsKey(processorType.toUpperCase());
    }

    /**
     * Returns all registered processor type names (useful for actuator endpoints).
     */
    public java.util.Set<String> getRegisteredTypes() {
        return processors.keySet();
    }
}
