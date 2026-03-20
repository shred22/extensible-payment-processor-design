# Payment Processing System — Architecture Overview

## The Problem
We have per-operation pipelines (Sale, Refund, Cancel, etc.), each with its own
Controller → Service → OutPort Adaptor chain. We need to dynamically select
**which payment processor** (Stripe, PayPal, Adyen) handles a request — without
changing existing pipelines when a new processor is added.

## How Strategy + Registry Work Together

```
                        ┌─────────────────────────────────────┐
  HTTP Request          │  ValidationFilter (OncePerRequest)   │
  ──────────────────►   │  1. Calls external Validation Svc    │
                        │  2. Gets back ProcessorType          │
                        │  3. Stores it in RequestContext       │
                        └──────────────┬──────────────────────┘
                                       │
                                       ▼
                        ┌──────────────────────────────────────┐
                        │  SaleController / RefundController    │
                        │  (unchanged, one per operation)       │
                        └──────────────┬───────────────────────┘
                                       │
                                       ▼
                        ┌──────────────────────────────────────┐
                        │  SaleService / RefundService          │
                        │  (operation-specific business logic)  │
                        └──────────────┬───────────────────────┘
                                       │
                                       ▼
                        ┌──────────────────────────────────────┐
                        │  SaleOutPortAdaptor                   │
                        │  1. Reads ProcessorType from Context  │
                        │  2. Asks Registry for processor       │
                        │  3. Calls processor.executeSale(...)  │
                        └──────────────┬───────────────────────┘
                                       │
                          ┌────────────┼────────────┐
                          ▼            ▼            ▼
                      ┌───────┐  ┌────────┐  ┌──────────┐
                      │Stripe │  │PayPal  │  │  Adyen   │
                      │Plugin │  │Plugin  │  │  Plugin  │  ← Just add a class
                      └───────┘  └────────┘  └──────────┘
```

```mermaid
flowchart TD
    HTTP["HTTP Request"]

    subgraph FILTER["Validation Filter Layer"]
        VF["ValidationFilter\n(OncePerRequestFilter)"]
        VS["External Validation Service"]
        RC["RequestContext\n(ThreadLocal)"]
    end

    subgraph CONTROLLERS["Controllers (unchanged per operation)"]
        SC["SaleController"]
        RFC["RefundController"]
        CC["CancelController\n..."]
    end

    subgraph SERVICES["Services (unchanged per operation)"]
        SS["SaleService"]
        RS["RefundService"]
        CS["CancelService\n..."]
    end

    subgraph OUTPORTS["OutPort Adaptors (resolve processor here)"]
        SO["SaleOutPortAdaptor"]
        RO["RefundOutPortAdaptor"]
        CO["CancelOutPortAdaptor\n..."]
    end

    subgraph REGISTRY["Processor Registry (shared, immutable)"]
        PR["ProcessorRegistry\nMap‹String, Object›\nauto-discovers @ProcessorQualifier beans"]
    end

    subgraph PROCESSORS["Processor Implementations (just add a class)"]
        ST["StripePaymentProcessor\n@ProcessorQualifier STRIPE\nimplements: Sale, Refund"]
        PP["PayPalPaymentProcessor\n@ProcessorQualifier PAYPAL\nimplements: Sale"]
        AD["AdyenPaymentProcessor\n@ProcessorQualifier ADYEN\nimplements: Sale, Refund\n(future — zero changes needed)"]
    end

    HTTP --> VF
    VF -- calls --> VS
    VS -- "ValidationResult\n+ single ProcessorType" --> VF
    VF -- "stores processorType" --> RC
    VF --> SC & RFC & CC

    SC --> SS
    RFC --> RS
    CC --> CS

    SS --> SO
    RS --> RO
    CS --> CO

    RC -. "reads processorType" .-> SO
    RC -. "reads processorType" .-> RO
    RC -. "reads processorType" .-> CO

    SO -- "getProcessor(type,\nSaleProcessor.class)" --> PR
    RO -- "getProcessor(type,\nRefundProcessor.class)" --> PR
    CO -- "getProcessor(type,\nCancelProcessor.class)" --> PR

    PR --> ST & PP & AD

    style FILTER fill:transparent,stroke:#7F77DD,stroke-width:2px
    style CONTROLLERS fill:transparent,stroke:#378ADD,stroke-width:2px
    style SERVICES fill:transparent,stroke:#378ADD,stroke-width:2px
    style OUTPORTS fill:transparent,stroke:#1D9E75,stroke-width:2px
    style REGISTRY fill:transparent,stroke:#D85A30,stroke-width:2px
    style PROCESSORS fill:transparent,stroke:#639922,stroke-width:2px

    style AD stroke-dasharray: 5 5
    style CC stroke-dasharray: 5 5
    style CS stroke-dasharray: 5 5
    style CO stroke-dasharray: 5 5
```

## Key Design Decisions

1. **ProcessorType is a String, NOT an Enum**
   Adding an enum value = modifying existing code = violates Open/Closed.

2. **Filter-based validation with ThreadLocal context**
   The ValidationFilter calls the external service, gets the ProcessorType,
   and stores it in a request-scoped ThreadLocal. Downstream layers read it.

3. **Self-registering processors via @ProcessorQualifier annotation**
   Each processor bean declares its type via a custom annotation. The Registry
   auto-discovers all beans implementing any processor interface at startup.

4. **Operation-specific interfaces (not one generic interface)**
   SaleProcessor, RefundProcessor, etc. each have their own typed request/response.
   A processor like Stripe implements whichever operations it supports.

5. **Resolution happens in the OutPort Adaptor (not a shared orchestrator)**
   This respects your existing architecture — each operation pipeline stays
   independent; only the outport adaptor gains the registry lookup.
