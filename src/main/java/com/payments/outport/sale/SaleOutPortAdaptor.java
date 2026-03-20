package com.payments.outport.sale;

import com.payments.model.RequestContext;
import com.payments.model.SaleRequest;
import com.payments.model.SaleResponse;
import com.payments.processor.api.SaleProcessor;
import com.payments.processor.registry.ProcessorRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * OutPort adaptor for the Sale operation.
 *
 * <p>Reads the single processor type from RequestContext (set by the
 * ValidationFilter, determined by the external validation service),
 * looks it up in the registry, and delegates the sale call.</p>
 *
 * <p><b>Open/Closed:</b> This class NEVER changes when a new processor is
 * added. The registry discovers new processors automatically.</p>
 */
@Component
public class SaleOutPortAdaptor {

    private static final Logger log = LoggerFactory.getLogger(SaleOutPortAdaptor.class);

    private final ProcessorRegistry registry;

    public SaleOutPortAdaptor(ProcessorRegistry registry) {
        this.registry = registry;
    }

    /**
     * Called by SaleService. Resolves the processor and executes the sale.
     */
    public SaleResponse processSale(SaleRequest request) {

        // 1. Get processor type from context (set by ValidationFilter)
        String processorType = RequestContext.getProcessorType();
        log.debug("Processing sale — processor: {}", processorType);

        // 2. Direct lookup — external service already decided the processor
        SaleProcessor processor = registry.getProcessor(processorType, SaleProcessor.class);

        // 3. Execute and return
        return processor.executeSale(request);
    }
}
