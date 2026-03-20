package com.payments.processor.api;

import com.payments.model.SaleRequest;
import com.payments.model.SaleResponse;

public interface AppleTap2PayProcessor {
    SaleResponse executeSale(SaleRequest request);
}
