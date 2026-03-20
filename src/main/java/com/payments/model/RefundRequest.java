package com.payments.model;

public record RefundRequest(
        String originalTransactionId,
        long refundAmountInCents,
        String reason
) {}
