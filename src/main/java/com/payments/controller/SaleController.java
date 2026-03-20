package com.payments.controller;

import com.payments.model.SaleRequest;
import com.payments.model.SaleResponse;
import com.payments.service.sale.SaleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Existing Sale REST controller. Unchanged by new processor additions.
 */
@RestController
@RequestMapping("/api/payments/sale")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    public ResponseEntity<SaleResponse> sale(@RequestBody SaleRequest request) {
        SaleResponse response = saleService.executeSale(request);
        return ResponseEntity.ok(response);
    }
}
