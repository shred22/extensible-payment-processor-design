package com.payments.outport.refund;

import com.payments.model.RefundRequest;
import com.payments.model.RefundResponse;
import com.payments.model.RequestContext;
import com.payments.processor.api.RefundProcessor;
import com.payments.processor.registry.ProcessorRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * OutPort adaptor for the Refund operation.
 * Same pattern as SaleOutPortAdaptor — direct lookup, no fallback logic.
 */
@Component
public class RefundOutPortAdaptor {

    private static final Logger log = LoggerFactory.getLogger(RefundOutPortAdaptor.class);

    private final ProcessorRegistry registry;

    public RefundOutPortAdaptor(ProcessorRegistry registry) {
        this.registry = registry;
    }

    public RefundResponse processRefund(RefundRequest request) {

        String processorType = RequestContext.getProcessorType();
        log.debug("Processing refund — processor: {}", processorType);

        RefundProcessor processor = registry.getProcessor(processorType, RefundProcessor.class);

        return processor.executeRefund(request);
    }
}
