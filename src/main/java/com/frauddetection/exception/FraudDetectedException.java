package com.frauddetection.exception;

/**
 * Exception thrown when fraud is detected for a transaction.
 * This prevents the transaction from being completed.
 */
public class FraudDetectedException extends RuntimeException {
    private final String fraudReason;

    public FraudDetectedException(String fraudReason) {
        super("Fraud detected: " + fraudReason);
        this.fraudReason = fraudReason;
    }

    public String getFraudReason() {
        return fraudReason;
    }
}
