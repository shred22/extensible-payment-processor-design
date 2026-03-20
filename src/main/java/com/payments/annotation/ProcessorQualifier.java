package com.payments.annotation;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class as a payment processor implementation and declares
 * which processor type it handles (e.g., "STRIPE", "PAYPAL").
 *
 * <p>This is the ONLY thing a new processor needs besides implementing
 * the operation interface(s). Spring auto-discovers the bean, and the
 * {@link com.payments.processor.registry.ProcessorRegistry} reads this
 * annotation to build its lookup map.</p>
 *
 * <p>Usage:</p>
 * <pre>
 * {@literal @}ProcessorQualifier("STRIPE")
 * public class StripePaymentProcessor implements SaleProcessor, RefundProcessor {
 *     ...
 * }
 * </pre>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component   // Makes it a Spring bean automatically
@Qualifier   // Allows Spring's own qualifier-based injection if needed
public @interface ProcessorQualifier {

    /**
     * The processor type identifier. Must be unique across all processors.
     * Convention: UPPER_SNAKE_CASE (e.g., "STRIPE", "PAY_PAL", "ADYEN").
     */
    String value();
}
