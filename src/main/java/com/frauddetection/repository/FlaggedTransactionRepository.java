package com.frauddetection.repository;

import com.frauddetection.entity.FlaggedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlaggedTransactionRepository extends JpaRepository<FlaggedTransaction, Long> {

    // Find all unreviewed flagged transactions
    List<FlaggedTransaction> findByReviewedFalse();

    // Find flagged transactions by account
    @Query("SELECT ft FROM FlaggedTransaction ft " +
           "WHERE ft.transaction.bankAccount.id = :accountId " +
           "ORDER BY ft.createdAt DESC")
    List<FlaggedTransaction> findFlaggedTransactionsByAccount(@Param("accountId") Long accountId);
}
