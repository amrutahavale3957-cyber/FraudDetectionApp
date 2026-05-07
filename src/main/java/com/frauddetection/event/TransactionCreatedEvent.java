package com.frauddetection.event;

import com.frauddetection.entity.Transaction;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Event published when a transaction is successfully created.
 * This event triggers asynchronous fraud detection processing.
 */
@Getter
public class TransactionCreatedEvent extends ApplicationEvent {
    private final Transaction transaction;

    public TransactionCreatedEvent(Object source, Transaction transaction) {
        super(source);
        this.transaction = transaction;
    }
}
