package com.payments.model;

public record SaleResponse(
        String transactionId,
        String status,
        String processorReferenceId,
        String processorType
) {}
