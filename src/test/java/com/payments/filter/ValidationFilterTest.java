package com.payments.filter;

import com.payments.model.RequestContext;
import com.payments.model.ValidationResult;
import com.payments.validation.PaymentValidationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidationFilterTest {

    @Mock private PaymentValidationService validationService;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private FilterChain filterChain;

    private ValidationFilter filter;

    @BeforeEach
    void setUp() {
        filter = new ValidationFilter(validationService);
    }

    @Test
    @DisplayName("sets RequestContext and continues chain on valid request")
    void validRequest() throws Exception {
        ValidationResult result = new ValidationResult(true, "STRIPE", null);
        when(validationService.validate(request)).thenReturn(result);

        // Capture what's in RequestContext when the chain is called
        doAnswer(invocation -> {
            assertThat(RequestContext.get()).isNotNull();
            assertThat(RequestContext.getProcessorType()).isEqualTo("STRIPE");
            return null;
        }).when(filterChain).doFilter(request, response);

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        // ThreadLocal must be cleared after the filter completes
        assertThat(RequestContext.get()).isNull();
    }

    @Test
    @DisplayName("returns 400 and does NOT continue chain on invalid request")
    void invalidRequest() throws Exception {
        ValidationResult result = new ValidationResult(false, null, "Card expired");
        when(validationService.validate(request)).thenReturn(result);

        StringWriter writer = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(writer));

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setStatus(400);
        verify(filterChain, never()).doFilter(any(), any());
        assertThat(writer.toString()).contains("Card expired");
        // ThreadLocal still cleared
        assertThat(RequestContext.get()).isNull();
    }

    @Test
    @DisplayName("clears ThreadLocal even when chain throws exception")
    void cleansUpOnException() throws Exception {
        ValidationResult result = new ValidationResult(true, "STRIPE", null);
        when(validationService.validate(request)).thenReturn(result);
        doThrow(new RuntimeException("boom"))
                .when(filterChain).doFilter(request, response);

        try {
            filter.doFilterInternal(request, response, filterChain);
        } catch (RuntimeException ignored) {
            // expected
        }

        // Critical: ThreadLocal must be cleared even on exception
        assertThat(RequestContext.get()).isNull();
    }
}
