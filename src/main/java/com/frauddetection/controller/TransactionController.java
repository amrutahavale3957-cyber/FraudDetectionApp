package com.frauddetection.controller;

import com.frauddetection.dto.TransactionDTO;
import com.frauddetection.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST API Controller for transaction operations.
 * Provides endpoints for credit/debit operations on accounts.
 * 
 * Note: Admin operations are handled in AdminController with Thymeleaf UI
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Process a debit transaction (withdrawal).
     * 
     * @param accountNumber The account number
     * @param amount Transaction amount
     * @param deviceId Device ID making the transaction
     * @param location Transaction location
     * @return Transaction details
     */
    @PostMapping("/api/accounts/{accountNumber}/debit")
    public ResponseEntity<TransactionDTO> processDebitTransaction(
        @PathVariable String accountNumber,
        @RequestBody TransactionDTO request) {
        
    log.info("Processing debit transaction for account: {}, amount: {}", accountNumber, request.getAmount());
    TransactionDTO transaction = transactionService.processDebitTransaction(
        accountNumber, request.getAmount(), request.getDeviceId(), request.getLocation());
        
    return new ResponseEntity<>(transaction, HttpStatus.OK);
    }

    /**
     * Process a credit transaction (deposit).
     * 
     * @param accountNumber The account number
     * @param amount Transaction amount
     * @param deviceId Device ID making the transaction
     * @param location Transaction location
     * @return Transaction details
     */
    @PostMapping("/api/accounts/{accountNumber}/credit")
    public ResponseEntity<TransactionDTO> processCreditTransaction(
        @PathVariable String accountNumber,
        @RequestBody TransactionDTO request) {
        
    log.info("Processing credit transaction for account: {}, amount: {}", accountNumber, request.getAmount());
    TransactionDTO transaction = transactionService.processCreditTransaction(
        accountNumber, request.getAmount(), request.getDeviceId(), request.getLocation());
        
    return new ResponseEntity<>(transaction, HttpStatus.OK);
    }

    /**
     * Get all transactions for an account.
     */
    @GetMapping("/api/accounts/{accountNumber}/transactions")
    public ResponseEntity<List<TransactionDTO>> getAccountTransactions(
            @PathVariable String accountNumber) {
        
        log.info("Fetching transactions for account: {}", accountNumber);
        List<TransactionDTO> transactions = transactionService.getAccountTransactions(accountNumber);
        
        return ResponseEntity.ok(transactions);
    }

    /**
     * Get a specific transaction by ID.
     */
    @GetMapping("/api/transactions/{id}")
    public ResponseEntity<TransactionDTO> getTransaction(@PathVariable Long id) {
        log.info("Fetching transaction with ID: {}", id);
        TransactionDTO transaction = transactionService.getTransaction(id);
        return ResponseEntity.ok(transaction);
    }

    /**
     * Get a transaction by transaction ID string.
     */
    @GetMapping("/api/transactions/txn/{transactionId}")
    public ResponseEntity<TransactionDTO> getTransactionByTransactionId(
            @PathVariable String transactionId) {
        
        log.info("Fetching transaction with transaction ID: {}", transactionId);
        TransactionDTO transaction = transactionService.getTransactionByTransactionId(transactionId);
        return ResponseEntity.ok(transaction);
    }
}

