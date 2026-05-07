package com.frauddetection.controller;

import com.frauddetection.dto.BankAccountDTO;
import com.frauddetection.service.BankAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * REST API Controller for bank account operations.
 * Provides endpoints for creating and retrieving bank accounts.
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Slf4j
public class BankAccountController {

    private final BankAccountService bankAccountService;

    /**
     * Create a new bank account.
     * 
     * @param customerId The customer ID who owns this account
     * @param initialBalance Initial balance
     * @return Created account
     */
    @PostMapping
    public ResponseEntity<BankAccountDTO> createAccount(
            @RequestParam Long customerId,
            @RequestParam BigDecimal initialBalance) {
        
        log.info("Creating account for customer {}", customerId);
        BankAccountDTO account = bankAccountService.createBankAccount(customerId, initialBalance);
        
        return new ResponseEntity<>(account, HttpStatus.CREATED);
    }

    /**
     * Get account by account number.
     * 
     * @param accountNumber The account number
     * @return Account details
     */
    @GetMapping("/{accountNumber}")
    public ResponseEntity<BankAccountDTO> getAccount(@PathVariable String accountNumber) {
        log.info("Retrieving account: {}", accountNumber);
        BankAccountDTO account = bankAccountService.getAccount(accountNumber);
        
        return new ResponseEntity<>(account, HttpStatus.OK);
    }

}
