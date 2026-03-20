package com.payments.service.refund;

import com.payments.model.RefundRequest;
import com.payments.model.RefundResponse;
import com.payments.outport.refund.RefundOutPortAdaptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RefundService {

    private static final Logger log = LoggerFactory.getLogger(RefundService.class);

    private final RefundOutPortAdaptor refundOutPort;

    public RefundService(RefundOutPortAdaptor refundOutPort) {
        this.refundOutPort = refundOutPort;
    }

    public RefundResponse executeRefund(RefundRequest request) {
        log.info("Processing refund for txn: {}", request.originalTransactionId());

        RefundResponse response = refundOutPort.processRefund(request);

        log.info("Refund completed — refundId: {}, status: {}",
                response.refundId(), response.status());
        return response;
    }
}
