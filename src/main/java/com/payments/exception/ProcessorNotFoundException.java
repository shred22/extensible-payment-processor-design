package com.payments.exception;

/**
 * Thrown when the ProcessorRegistry cannot find an implementation
 * for the requested processor type.
 */
public class ProcessorNotFoundException extends RuntimeException {

    private final String processorType;

    public ProcessorNotFoundException(String processorType) {
        super("No processor implementation found for type: " + processorType);
        this.processorType = processorType;
    }

    public String getProcessorType() {
        return processorType;
    }
}
