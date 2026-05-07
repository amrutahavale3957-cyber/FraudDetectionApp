package com.frauddetection.service;

import com.frauddetection.dto.TransactionDTO;
import com.frauddetection.entity.BankAccount;
import com.frauddetection.entity.Transaction;
import com.frauddetection.event.TransactionCreatedEvent;
import com.frauddetection.exception.FrozenAccountException;
import com.frauddetection.exception.InsufficientBalanceException;
import com.frauddetection.exception.ResourceNotFoundException;
import com.frauddetection.repository.BankAccountRepository;
import com.frauddetection.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for processing transactions.
 * Responsible for:
 * - Creating and managing transactions
 * - Validating account status and balance
 * - Publishing events for asynchronous processing
 * - Debit transaction handling
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BankAccountRepository bankAccountRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Process a debit transaction with proper validation and event publishing.
     * Steps:
     * 1. Validate account exists and is active
     * 2. Check account is not frozen
     * 3. Validate sufficient balance
     * 4. Deduct amount from balance
     * 5. Create transaction record
     * 6. Publish event for async fraud detection
     */
    public TransactionDTO processDebitTransaction(String accountNumber, BigDecimal amount, 
                                                   String deviceId, String location) {
        log.info("Processing debit transaction for account: {}, amount: {}", accountNumber, amount);

        // Find the account
        BankAccount account = bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "accountNumber", accountNumber));

        // Check if account is frozen
        if (account.getStatus() == BankAccount.AccountStatus.FROZEN) {
            throw new FrozenAccountException(accountNumber);
        }

        // Check sufficient balance
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(accountNumber, amount, account.getBalance());
        }

        // Deduct amount from balance
        account.setBalance(account.getBalance().subtract(amount));
        bankAccountRepository.save(account);

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .transactionId(generateTransactionId())
                .bankAccount(account)
                .amount(amount)
                .transactionType(Transaction.TransactionType.DEBIT)
                .deviceId(deviceId)
                .location(location)
                .status(Transaction.TransactionStatus.COMPLETED)
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction {} created successfully", savedTransaction.getTransactionId());

        // Publish event for asynchronous fraud detection
        eventPublisher.publishEvent(new TransactionCreatedEvent(this, savedTransaction));

        return mapToDTO(savedTransaction);
    }

    /**
     * Process a credit transaction (deposit) with similar validation.
     */
    public TransactionDTO processCreditTransaction(String accountNumber, BigDecimal amount,
                                                    String deviceId, String location) {
        log.info("Processing credit transaction for account: {}, amount: {}", accountNumber, amount);

        BankAccount account = bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "accountNumber", accountNumber));

        // Add amount to balance
        account.setBalance(account.getBalance().add(amount));
        bankAccountRepository.save(account);

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .transactionId(generateTransactionId())
                .bankAccount(account)
                .amount(amount)
                .transactionType(Transaction.TransactionType.CREDIT)
                .deviceId(deviceId)
                .location(location)
                .status(Transaction.TransactionStatus.COMPLETED)
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction {} created successfully", savedTransaction.getTransactionId());

        // Publish event for async processing
        eventPublisher.publishEvent(new TransactionCreatedEvent(this, savedTransaction));

        return mapToDTO(savedTransaction);
    }

    /**
     * Retrieve all transactions for an account.
     */
    @Transactional(readOnly = true)
    public List<TransactionDTO> getAccountTransactions(String accountNumber) {
        BankAccount account = bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "accountNumber", accountNumber));

        return transactionRepository.findByBankAccountIdOrderByCreatedAtDesc(account.getId())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific transaction by ID.
     */
    @Transactional(readOnly = true)
    public TransactionDTO getTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", id));
        return mapToDTO(transaction);
    }

    /**
     * Get a transaction by transaction ID string.
     */
    @Transactional(readOnly = true)
    public TransactionDTO getTransactionByTransactionId(String transactionId) {
        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "transactionId", transactionId));
        return mapToDTO(transaction);
    }

    /**
     * Generate a unique transaction ID.
     */
    private String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Map Transaction entity to DTO.
     */
    private TransactionDTO mapToDTO(Transaction transaction) {
        return TransactionDTO.builder()
                .id(transaction.getId())
                .transactionId(transaction.getTransactionId())
                .accountNumber(transaction.getBankAccount().getAccountNumber())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType().toString())
                .deviceId(transaction.getDeviceId())
                .location(transaction.getLocation())
                .status(transaction.getStatus().toString())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
