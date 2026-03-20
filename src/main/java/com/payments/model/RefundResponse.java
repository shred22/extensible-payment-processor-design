package com.payments.model;

public record RefundResponse(
        String refundId,
        String status,
        String processorReferenceId,
        String processorType
) {}
