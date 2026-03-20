package com.payments.registry;

import com.payments.annotation.ProcessorQualifier;
import com.payments.exception.OperationNotSupportedException;
import com.payments.exception.ProcessorNotFoundException;
import com.payments.model.SaleRequest;
import com.payments.model.SaleResponse;
import com.payments.model.RefundRequest;
import com.payments.model.RefundResponse;
import com.payments.processor.api.RefundProcessor;
import com.payments.processor.api.SaleProcessor;
import com.payments.processor.registry.ProcessorRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProcessorRegistryTest {

    private ApplicationContext mockContext;

    // ── Test doubles (no Stripe/PayPal dependency) ──

    @ProcessorQualifier("TEST_FULL")
    static class FullProcessor implements SaleProcessor, RefundProcessor {
        @Override
        public SaleResponse executeSale(SaleRequest req) {
            return new SaleResponse("t1", "OK", "ref1", "TEST_FULL");
        }
        @Override
        public RefundResponse executeRefund(RefundRequest req) {
            return new RefundResponse("r1", "OK", "ref2", "TEST_FULL");
        }
    }

    @ProcessorQualifier("TEST_SALE_ONLY")
    static class SaleOnlyProcessor implements SaleProcessor {
        @Override
        public SaleResponse executeSale(SaleRequest req) {
            return new SaleResponse("t2", "OK", "ref3", "TEST_SALE_ONLY");
        }
    }

    @BeforeEach
    void setUp() {
        mockContext = mock(ApplicationContext.class);
    }

    private ProcessorRegistry buildRegistry(Object... beans) {
        Map<String, Object> beanMap = new java.util.LinkedHashMap<>();
        for (int i = 0; i < beans.length; i++) {
            beanMap.put("bean" + i, beans[i]);
        }
        when(mockContext.getBeansWithAnnotation(ProcessorQualifier.class))
                .thenReturn(beanMap);
        return new ProcessorRegistry(mockContext);
    }

    // ─────────────────────────────────────────────
    //  getProcessor() tests
    // ─────────────────────────────────────────────

    @Nested
    @DisplayName("getProcessor()")
    class GetProcessor {

        @Test
        @DisplayName("resolves correct processor by type and operation")
        void resolvesCorrectly() {
            ProcessorRegistry registry = buildRegistry(new FullProcessor());

            SaleProcessor sale = registry.getProcessor("TEST_FULL", SaleProcessor.class);
            assertThat(sale).isInstanceOf(FullProcessor.class);

            RefundProcessor refund = registry.getProcessor("TEST_FULL", RefundProcessor.class);
            assertThat(refund).isInstanceOf(FullProcessor.class);
        }

        @Test
        @DisplayName("is case-insensitive for processor type")
        void caseInsensitive() {
            ProcessorRegistry registry = buildRegistry(new FullProcessor());

            assertThat(registry.getProcessor("test_full", SaleProcessor.class))
                    .isInstanceOf(FullProcessor.class);
            assertThat(registry.getProcessor("Test_Full", SaleProcessor.class))
                    .isInstanceOf(FullProcessor.class);
        }

        @Test
        @DisplayName("throws ProcessorNotFoundException for unknown type")
        void unknownType() {
            ProcessorRegistry registry = buildRegistry(new FullProcessor());

            assertThatThrownBy(() -> registry.getProcessor("UNKNOWN", SaleProcessor.class))
                    .isInstanceOf(ProcessorNotFoundException.class)
                    .hasMessageContaining("UNKNOWN");
        }

        @Test
        @DisplayName("throws OperationNotSupportedException when processor lacks interface")
        void operationNotSupported() {
            ProcessorRegistry registry = buildRegistry(new SaleOnlyProcessor());

            // SaleOnlyProcessor does NOT implement RefundProcessor
            assertThatThrownBy(() ->
                    registry.getProcessor("TEST_SALE_ONLY", RefundProcessor.class))
                    .isInstanceOf(OperationNotSupportedException.class)
                    .hasMessageContaining("TEST_SALE_ONLY")
                    .hasMessageContaining("RefundProcessor");
        }
    }

    // ─────────────────────────────────────────────
    //  Startup validation
    // ─────────────────────────────────────────────

    @Nested
    @DisplayName("Startup validation")
    class StartupValidation {

        @Test
        @DisplayName("detects duplicate processor types at startup")
        void duplicateDetection() {
            // Two beans with same @ProcessorQualifier("TEST_FULL")
            assertThatThrownBy(() -> buildRegistry(new FullProcessor(), new FullProcessor()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Duplicate processor type");
        }

        @Test
        @DisplayName("reports registered types for monitoring")
        void registeredTypes() {
            ProcessorRegistry registry = buildRegistry(
                    new FullProcessor(), new SaleOnlyProcessor());

            assertThat(registry.getRegisteredTypes())
                    .containsExactlyInAnyOrder("TEST_FULL", "TEST_SALE_ONLY");
        }
    }
}
