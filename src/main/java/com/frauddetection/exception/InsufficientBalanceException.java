package com.frauddetection.exception;

/**
 * Exception thrown when account balance is insufficient for a debit transaction.
 */
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String accountNumber, java.math.BigDecimal required, java.math.BigDecimal available) {
        super("Insufficient balance for account " + accountNumber + ". Required: " + required + ", Available: " + available);
    }
}
