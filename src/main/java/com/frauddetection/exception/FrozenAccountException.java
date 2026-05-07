package com.frauddetection.exception;

/**
 * Exception thrown when a transaction is attempted on a frozen account.
 * This is a business logic exception that prevents further transactions.
 */
public class FrozenAccountException extends RuntimeException {
    public FrozenAccountException(String accountNumber) {
        super("Account " + accountNumber + " is frozen. No transactions are allowed.");
    }
}
