package com.payments.controller;

import com.payments.model.RefundRequest;
import com.payments.model.RefundResponse;
import com.payments.service.refund.RefundService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments/refund")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @PostMapping
    public ResponseEntity<RefundResponse> refund(@RequestBody RefundRequest request) {
        RefundResponse response = refundService.executeRefund(request);
        return ResponseEntity.ok(response);
    }
}
