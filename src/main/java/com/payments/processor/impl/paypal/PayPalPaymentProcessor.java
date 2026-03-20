package com.payments.processor.impl.paypal;

import com.payments.annotation.ProcessorQualifier;
import com.payments.model.SaleRequest;
import com.payments.model.SaleResponse;
import com.payments.processor.api.SaleProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PayPal processor — supports Sale only.
 *
 * <p>Demonstrates that a processor does NOT need to implement every
 * operation. If the registry tries to resolve PayPal for Refund,
 * it will skip it (via {@code resolveFirst}) or throw
 * {@code OperationNotSupportedException} (via {@code getProcessor}).</p>
 */
@ProcessorQualifier("PAYPAL")
public class PayPalPaymentProcessor implements SaleProcessor {

    private static final Logger log = LoggerFactory.getLogger(PayPalPaymentProcessor.class);

    @Override
    public SaleResponse executeSale(SaleRequest request) {
        log.info("Executing sale via PayPal for order: {}", request.orderId());

        return new SaleResponse(
                "paypal-txn-" + System.nanoTime(),
                "APPROVED",
                "pp_ref_789",
                "PAYPAL"
        );
    }
}
