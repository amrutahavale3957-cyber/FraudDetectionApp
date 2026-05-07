package com.frauddetection.service;

import com.frauddetection.dto.BankAccountDTO;
import com.frauddetection.entity.BankAccount;
import com.frauddetection.entity.Customer;
import com.frauddetection.exception.ResourceNotFoundException;
import com.frauddetection.repository.BankAccountRepository;
import com.frauddetection.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing bank account operations.
 * Handles account creation, freeze/unfreeze, and status checks.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final CustomerRepository customerRepository;

    /**
     * Create a new bank account for a customer.
     */
    public BankAccountDTO createBankAccount(Long customerId, BigDecimal initialBalance) {
        log.info("Creating bank account for customer: {}", customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));

        BankAccount account = BankAccount.builder()
                .accountNumber(generateAccountNumber())
                .customer(customer)
                .balance(initialBalance)
                .status(BankAccount.AccountStatus.ACTIVE)
                .build();

        BankAccount savedAccount = bankAccountRepository.save(account);
        return mapToDTO(savedAccount);
    }

    /**
     * Get bank account by account number.
     */
    @Transactional(readOnly = true)
    public BankAccountDTO getAccount(String accountNumber) {
        BankAccount account = bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "accountNumber", accountNumber));
        return mapToDTO(account);
    }

    /**
     * Get all accounts for a customer.
     */
    @Transactional(readOnly = true)
    public List<BankAccountDTO> getCustomerAccounts(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));

        return customer.getBankAccounts().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Freeze an account to prevent transactions.
     */
    public BankAccountDTO freezeAccount(String accountNumber) {
        BankAccount account = bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "accountNumber", accountNumber));

        account.setStatus(BankAccount.AccountStatus.FROZEN);
        BankAccount updatedAccount = bankAccountRepository.save(account);
        log.warn("Account {} frozen", accountNumber);
        return mapToDTO(updatedAccount);
    }

    /**
     * Unfreeze an account to restore transaction capability.
     */
    public BankAccountDTO unfreezeAccount(String accountNumber) {
        BankAccount account = bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "accountNumber", accountNumber));

        account.setStatus(BankAccount.AccountStatus.ACTIVE);
        BankAccount updatedAccount = bankAccountRepository.save(account);
        log.info("Account {} unfrozen", accountNumber);
        return mapToDTO(updatedAccount);
    }

    /**
     * Check if an account is frozen.
     */
    @Transactional(readOnly = true)
    public boolean isAccountFrozen(String accountNumber) {
        BankAccount account = bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", "accountNumber", accountNumber));
        return account.getStatus() == BankAccount.AccountStatus.FROZEN;
    }

    /**
     * Generate a unique account number.
     */
    private String generateAccountNumber() {
        return "ACC-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private BankAccountDTO mapToDTO(BankAccount account) {
        return BankAccountDTO.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .customerId(account.getCustomer().getId())
                .balance(account.getBalance())
                .status(account.getStatus().toString())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
