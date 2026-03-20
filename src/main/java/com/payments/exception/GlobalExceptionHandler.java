package com.payments.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates domain exceptions into RFC 7807 Problem Detail responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ProcessorNotFoundException.class)
    public ProblemDetail handleProcessorNotFound(ProcessorNotFoundException ex) {
        log.error("Processor resolution failed: {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        problem.setTitle("Processor Unavailable");
        problem.setProperty("processorType", ex.getProcessorType());
        return problem;
    }

    @ExceptionHandler(OperationNotSupportedException.class)
    public ProblemDetail handleOperationNotSupported(OperationNotSupportedException ex) {
        log.error("Operation not supported: {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        problem.setTitle("Operation Not Supported");
        problem.setProperty("processorType", ex.getProcessorType());
        problem.setProperty("operation", ex.getOperation());
        return problem;
    }

    @ExceptionHandler(PaymentValidationException.class)
    public ProblemDetail handleValidationFailure(PaymentValidationException ex) {
        log.warn("Payment validation failed: {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Validation Failed");
        return problem;
    }
}
