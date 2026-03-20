package com.payments.processor.api;

import com.payments.model.SaleRequest;
import com.payments.model.SaleResponse;

/**
 * Strategy interface for the Sale operation.
 *
 * <p>Each payment processor that supports Sale implements this interface.
 * The method signature uses operation-specific types — no generics, no
 * casting, no type erasure problems.</p>
 *
 * <p>To add a new processor that supports Sale:</p>
 * <ol>
 *   <li>Create a class</li>
 *   <li>Annotate with {@code @ProcessorQualifier("YOUR_TYPE")}</li>
 *   <li>Implement this interface</li>
 *   <li>Done. No other file changes needed.</li>
 * </ol>
 */
public interface SaleProcessor {

    SaleResponse executeSale(SaleRequest request);
}
