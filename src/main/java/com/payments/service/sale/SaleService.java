package com.payments.service.sale;

import com.payments.model.SaleRequest;
import com.payments.model.SaleResponse;
import com.payments.outport.sale.SaleOutPortAdaptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Sale business logic service.
 *
 * <p>This represents your EXISTING service. It contains operation-specific
 * business logic (enrichment, fraud checks, logging, etc.) and delegates
 * to the outport adaptor for the actual processor call.</p>
 *
 * <p>This class does NOT know about Stripe, PayPal, or any processor.
 * It does NOT change when a new processor is added.</p>
 */
@Service
public class SaleService {

    private static final Logger log = LoggerFactory.getLogger(SaleService.class);

    private final SaleOutPortAdaptor saleOutPort;

    public SaleService(SaleOutPortAdaptor saleOutPort) {
        this.saleOutPort = saleOutPort;
    }

    public SaleResponse executeSale(SaleRequest request) {
        log.info("Processing sale for merchant: {}, order: {}",
                request.merchantId(), request.orderId());

        // ── Your existing business logic goes here ──
        // e.g., fraud scoring, enrichment, idempotency check, audit log

        // Delegate to outport — processor resolution happens there
        SaleResponse response = saleOutPort.processSale(request);

        // ── Post-processing logic ──
        // e.g., persist transaction, send Kafka event, update metrics

        log.info("Sale completed — txnId: {}, status: {}",
                response.transactionId(), response.status());
        return response;
    }
}
