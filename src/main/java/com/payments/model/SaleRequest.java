package com.payments.model;

// ─────────────────────────────────────────────
// These represent your PRE-EXISTING models.
// Each operation has its own typed request/response.
// Nothing here changes when you add a new processor.
// ─────────────────────────────────────────────

// ── Sale ──
public record SaleRequest(
        String merchantId,
        String cardToken,
        long amountInCents,
        String currency,
        String orderId
) {}
