package com.payments.exception;

/**
 * Thrown when a processor is found but does not support the
 * requested operation (e.g., Stripe exists but doesn't implement RefundProcessor).
 */
public class OperationNotSupportedException extends RuntimeException {

    private final String processorType;
    private final String operation;

    public OperationNotSupportedException(String processorType, String operation) {
        super("Processor '%s' does not support operation: %s".formatted(processorType, operation));
        this.processorType = processorType;
        this.operation = operation;
    }

    public String getProcessorType() {
        return processorType;
    }

    public String getOperation() {
        return operation;
    }
}
