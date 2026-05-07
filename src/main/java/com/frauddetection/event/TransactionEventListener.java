package com.frauddetection.event;

import com.frauddetection.entity.BankAccount;
import com.frauddetection.entity.Transaction;
import com.frauddetection.repository.BankAccountRepository;
import com.frauddetection.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Asynchronous event listener for transaction creation events.
 * Performs fraud detection in a separate thread pool to avoid blocking the main transaction flow.
 * If fraud is detected, the account is automatically frozen.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventListener {

    private final FraudDetectionService fraudDetectionService;
    private final BankAccountRepository bankAccountRepository;

    @EventListener
    @Async
    @Transactional
    public void handleTransactionCreated(TransactionCreatedEvent event) {
        Transaction transaction = event.getTransaction();
        
        log.info("Processing fraud detection for transaction: {}", transaction.getTransactionId());

        // Run fraud detection
        String fraudReason = fraudDetectionService.detectFraud(transaction);

        if (fraudReason != null) {
            // Fraud detected - flag the transaction
            fraudDetectionService.flagTransaction(transaction, fraudReason);

            // Automatically freeze the account to prevent further fraudulent transactions
            freezeAccount(transaction.getBankAccount());
        } else {
            log.info("Transaction {} passed fraud detection checks", transaction.getTransactionId());
        }
    }

    /**
     * Freeze a bank account to prevent further transactions.
     * This is a critical security measure when fraud is detected.
     */
    private void freezeAccount(BankAccount bankAccount) {
        BankAccount account = bankAccountRepository.findById(bankAccount.getId())
                .orElse(bankAccount);
        
        account.setStatus(BankAccount.AccountStatus.FROZEN);
        bankAccountRepository.save(account);
        
        log.warn("Account {} has been FROZEN due to fraud detection", account.getAccountNumber());
    }
}
