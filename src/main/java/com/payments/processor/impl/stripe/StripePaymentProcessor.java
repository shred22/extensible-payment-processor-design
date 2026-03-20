package com.payments.processor.impl.stripe;

import com.payments.annotation.ProcessorQualifier;
import com.payments.model.RefundRequest;
import com.payments.model.RefundResponse;
import com.payments.model.SaleRequest;
import com.payments.model.SaleResponse;
import com.payments.processor.api.RefundProcessor;
import com.payments.processor.api.SaleProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stripe payment processor — supports Sale and Refund.
 *
 * <p>THIS IS THE ENTIRE FILE needed to add Stripe as a processor.
 * No other files are modified. The {@code @ProcessorQualifier} annotation
 * makes it a Spring bean AND registers it in the ProcessorRegistry.</p>
 */
@ProcessorQualifier("STRIPE")
public class StripePaymentProcessor implements SaleProcessor, RefundProcessor {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentProcessor.class);

    // In real code, inject Stripe SDK client, config, etc.
    // private final StripeClient stripeClient;

    @Override
    public SaleResponse executeSale(SaleRequest request) {
        log.info("Executing sale via Stripe for order: {}", request.orderId());

        // Real implementation: call Stripe Charges API / PaymentIntents API
        // StripeCharge charge = stripeClient.charges().create(...)

        return new SaleResponse(
                "stripe-txn-" + System.nanoTime(),
                "APPROVED",
                "ch_stripe_ref_123",
                "STRIPE"
        );
    }

    @Override
    public RefundResponse executeRefund(RefundRequest request) {
        log.info("Executing refund via Stripe for txn: {}", request.originalTransactionId());

        // Real implementation: call Stripe Refunds API
        // StripeRefund refund = stripeClient.refunds().create(...)

        return new RefundResponse(
                "stripe-refund-" + System.nanoTime(),
                "REFUNDED",
                "re_stripe_ref_456",
                "STRIPE"
        );
    }
}
