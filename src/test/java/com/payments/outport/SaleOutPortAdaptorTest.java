package com.payments.outport;

import com.payments.exception.ProcessorNotFoundException;
import com.payments.model.*;
import com.payments.processor.api.SaleProcessor;
import com.payments.processor.registry.ProcessorRegistry;
import com.payments.outport.sale.SaleOutPortAdaptor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleOutPortAdaptorTest {

    @Mock
    private ProcessorRegistry registry;

    @InjectMocks
    private SaleOutPortAdaptor adaptor;

    private final SaleRequest saleRequest = new SaleRequest(
            "merchant-1", "tok_visa", 5000L, "USD", "order-123");

    @AfterEach
    void tearDown() {
        RequestContext.clear();
    }

    @Test
    @DisplayName("resolves processor from context and delegates sale execution")
    void happyPath() {
        // Arrange: simulate what the ValidationFilter would set
        RequestContext.set(new ValidationResult(true, "STRIPE", null));

        SaleProcessor mockProcessor = mock(SaleProcessor.class);
        SaleResponse expectedResponse = new SaleResponse(
                "txn-1", "APPROVED", "ref-1", "STRIPE");

        when(registry.getProcessor("STRIPE", SaleProcessor.class))
                .thenReturn(mockProcessor);
        when(mockProcessor.executeSale(saleRequest))
                .thenReturn(expectedResponse);

        // Act
        SaleResponse actual = adaptor.processSale(saleRequest);

        // Assert
        assertThat(actual.transactionId()).isEqualTo("txn-1");
        assertThat(actual.status()).isEqualTo("APPROVED");
        assertThat(actual.processorType()).isEqualTo("STRIPE");

        verify(registry).getProcessor("STRIPE", SaleProcessor.class);
        verify(mockProcessor).executeSale(saleRequest);
    }

    @Test
    @DisplayName("propagates ProcessorNotFoundException when type is unknown")
    void unknownProcessor() {
        RequestContext.set(new ValidationResult(true, "UNKNOWN", null));

        when(registry.getProcessor("UNKNOWN", SaleProcessor.class))
                .thenThrow(new ProcessorNotFoundException("UNKNOWN"));

        assertThatThrownBy(() -> adaptor.processSale(saleRequest))
                .isInstanceOf(ProcessorNotFoundException.class)
                .hasMessageContaining("UNKNOWN");
    }

    @Test
    @DisplayName("passes null to registry when no context is set (defensive)")
    void noContextSet() {
        // RequestContext not set — getProcessorType() returns null
        when(registry.getProcessor(null, SaleProcessor.class))
                .thenThrow(new ProcessorNotFoundException("null"));

        assertThatThrownBy(() -> adaptor.processSale(saleRequest))
                .isInstanceOf(ProcessorNotFoundException.class);
    }
}
