package com.frauddetection.repository;

import com.frauddetection.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionId(String transactionId);

    List<Transaction> findByBankAccountId(Long bankAccountId);

    List<Transaction> findByBankAccountIdOrderByCreatedAtDesc(Long bankAccountId);

    // Query to find transactions within a time window for fraud detection
    @Query("SELECT t FROM Transaction t WHERE t.bankAccount.id = :accountId " +
           "AND t.createdAt BETWEEN :startTime AND :endTime")
    List<Transaction> findRecentTransactions(
            @Param("accountId") Long accountId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // Query to check for distinct device IDs for an account
    @Query("SELECT DISTINCT t.deviceId FROM Transaction t WHERE t.bankAccount.id = :accountId")
    List<String> findDistinctDeviceIds(@Param("accountId") Long accountId);

    // Query to check for distinct locations for an account
    @Query("SELECT DISTINCT t.location FROM Transaction t WHERE t.bankAccount.id = :accountId")
    List<String> findDistinctLocations(@Param("accountId") Long accountId);
}

