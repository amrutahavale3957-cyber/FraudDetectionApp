package com.frauddetection.service;

import com.frauddetection.entity.BankAccount;
import com.frauddetection.entity.FlaggedTransaction;
import com.frauddetection.entity.Transaction;
import com.frauddetection.exception.FraudDetectedException;
import com.frauddetection.repository.FlaggedTransactionRepository;
import com.frauddetection.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service responsible for detecting fraudulent transactions.
 * Implements multiple fraud detection rules and flags suspicious transactions.
 *
 * Rules implemented:
 * 1. High amount threshold (default: 100,000)
 * 2. Velocity check: More than 3 transactions in 1 minute
 * 3. New device/location detection
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionService {

    private final TransactionRepository transactionRepository;
    private final FlaggedTransactionRepository flaggedTransactionRepository;

    @Value("${fraud.detection.high-amount-threshold:100000}")
    private BigDecimal highAmountThreshold;

    @Value("${fraud.detection.velocity-limit:3}")
    private int velocityLimit;

    @Value("${fraud.detection.velocity-window-minutes:1}")
    private int velocityWindowMinutes;

    /**
     * Checks if a transaction is fraudulent based on multiple detection rules.
     * Returns null if transaction is legitimate, otherwise returns fraud reason.
     */
    public String detectFraud(Transaction transaction) {
        String fraudReason = null;

        // Rule 1: Check high amount threshold
        if (transaction.getAmount().compareTo(highAmountThreshold) > 0) {
            fraudReason = "High transaction amount: " + transaction.getAmount();
            log.warn("Fraud detected - High amount for account {}: {}", 
                    transaction.getBankAccount().getAccountNumber(), fraudReason);
            return fraudReason;
        }

        // Rule 2: Check transaction velocity (rate limiting)
        if (isVelocityExceeded(transaction.getBankAccount())) {
            fraudReason = "Excessive transaction velocity: More than " + velocityLimit + 
                         " transactions in " + velocityWindowMinutes + " minute(s)";
            log.warn("Fraud detected - Velocity exceeded for account {}: {}", 
                    transaction.getBankAccount().getAccountNumber(), fraudReason);
            return fraudReason;
        }

        // Rule 3: Check for new device or location
        String newDeviceOrLocation = isNewDeviceOrLocation(transaction);
        if (newDeviceOrLocation != null) {
            fraudReason = newDeviceOrLocation;
            log.warn("Fraud detected - New device/location for account {}: {}", 
                    transaction.getBankAccount().getAccountNumber(), fraudReason);
            return fraudReason;
        }

        return null; // No fraud detected
    }

    /**
     * Check if transaction velocity exceeds the threshold.
     * Counts transactions from the same account in the last N minutes.
     */
    private boolean isVelocityExceeded(BankAccount bankAccount) {
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(velocityWindowMinutes);
        LocalDateTime endTime = LocalDateTime.now();

        List<Transaction> recentTransactions = transactionRepository
                .findRecentTransactions(bankAccount.getId(), startTime, endTime);

        // Count completed transactions only to avoid counting pending ones
        long completedCount = recentTransactions.stream()
                .filter(t -> t.getStatus() == Transaction.TransactionStatus.COMPLETED)
                .count();

        return completedCount > velocityLimit;
    }

    /**
     * Check if the transaction uses a new (previously unseen) device ID or location.
     */
    private String isNewDeviceOrLocation(Transaction transaction) {
        Long accountId = transaction.getBankAccount().getId();

        // Get distinct device IDs used by this account previously
        List<String> knownDevices = transactionRepository.findDistinctDeviceIds(accountId);
        if (!knownDevices.contains(transaction.getDeviceId())) {
            return "Transaction from new device: " + transaction.getDeviceId();
        }

        // Get distinct locations used by this account previously
        List<String> knownLocations = transactionRepository.findDistinctLocations(accountId);
        if (!knownLocations.contains(transaction.getLocation())) {
            return "Transaction from new location: " + transaction.getLocation();
        }

        return null;
    }

    /**
     * Flag a transaction as fraudulent and create a FlaggedTransaction record.
     * This should only be called if fraud was detected and transaction should be prevented.
     */
    @Transactional
    public FlaggedTransaction flagTransaction(Transaction transaction, String fraudReason) {
        log.info("Flagging transaction {} with reason: {}", transaction.getTransactionId(), fraudReason);

        FlaggedTransaction flagged = FlaggedTransaction.builder()
                .transaction(transaction)
                .fraudReason(fraudReason)
                .reviewed(false)
                .build();

        return flaggedTransactionRepository.save(flagged);
    }
}
