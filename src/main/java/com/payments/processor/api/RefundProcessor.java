package com.payments.processor.api;

import com.payments.model.RefundRequest;
import com.payments.model.RefundResponse;

/**
 * Strategy interface for the Refund operation.
 * Same open/closed principle as SaleProcessor.
 */
public interface RefundProcessor {

    RefundResponse executeRefund(RefundRequest request);
}
