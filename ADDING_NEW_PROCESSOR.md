# Adding a New Processor — Step-by-Step

## The Whole Process: ONE file, ZERO changes to existing code

### Example: Adding Adyen as a payment processor

Create this single file:

```java
package com.payments.processor.impl.adyen;

import com.payments.annotation.ProcessorQualifier;
import com.payments.model.*;
import com.payments.processor.api.SaleProcessor;
import com.payments.processor.api.RefundProcessor;

@ProcessorQualifier("ADYEN")
public class AdyenPaymentProcessor implements SaleProcessor, RefundProcessor {

    // Inject Adyen SDK client via constructor
    // private final AdyenClient adyenClient;

    @Override
    public SaleResponse executeSale(SaleRequest request) {
        // Call Adyen API
        return new SaleResponse(...);
    }

    @Override
    public RefundResponse executeRefund(RefundRequest request) {
        // Call Adyen API
        return new RefundResponse(...);
    }
}
```

### That's it. Here's what you did NOT touch:
- ❌ No enum modified
- ❌ No registry/factory updated
- ❌ No controller changed
- ❌ No service changed
- ❌ No outport adaptor changed
- ❌ No filter changed
- ❌ No configuration added

### What happens at startup:
1. Spring scans and finds `@ProcessorQualifier("ADYEN")` (which includes `@Component`)
2. `ProcessorRegistry` constructor calls `getBeansWithAnnotation(ProcessorQualifier.class)`
3. It finds the new bean, reads the annotation value → `"ADYEN"`
4. Adds it to the internal map: `"ADYEN" → AdyenPaymentProcessor`
5. Log output: `Registered payment processor: ADYEN → AdyenPaymentProcessor`

### What happens at runtime:
1. ValidationFilter calls external service → returns `processorTypes: ["ADYEN"]`
2. SaleOutPortAdaptor reads context → asks registry: `resolveFirst(["ADYEN"], SaleProcessor.class)`
3. Registry finds `AdyenPaymentProcessor`, confirms it implements `SaleProcessor` → returns it
4. `executeSale()` is called on the Adyen implementation


## Adding a processor that only supports SOME operations

If Adyen only supports Sale but not Refund, just implement `SaleProcessor` only:

```java
@ProcessorQualifier("ADYEN")
public class AdyenPaymentProcessor implements SaleProcessor {
    // Only Sale — no RefundProcessor interface
}
```

If the validation service returns `["ADYEN", "STRIPE"]` for a refund:
- Registry tries ADYEN → doesn't implement RefundProcessor → skips
- Registry tries STRIPE → implements RefundProcessor → returns it


## Adding a NEW operation type (e.g., Capture)

1. Create the interface:
   ```java
   public interface CaptureProcessor {
       CaptureResponse executeCapture(CaptureRequest request);
   }
   ```

2. Create the outport adaptor (same 10-line pattern as SaleOutPortAdaptor)

3. Have relevant processors implement it:
   ```java
   @ProcessorQualifier("STRIPE")
   public class StripePaymentProcessor
           implements SaleProcessor, RefundProcessor, CaptureProcessor {
       // ...add executeCapture()
   }
   ```

The registry, filter, and context don't change at all.
