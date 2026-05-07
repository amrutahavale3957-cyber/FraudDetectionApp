package com.frauddetection.service;

import com.frauddetection.dto.FlaggedTransactionDTO;
import com.frauddetection.entity.FlaggedTransaction;
import com.frauddetection.exception.ResourceNotFoundException;
import com.frauddetection.repository.FlaggedTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for administrative operations on flagged transactions.
 * Manages review of suspicious transactions and account actions.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AdminService {

    private final FlaggedTransactionRepository flaggedTransactionRepository;

    /**
     * Get all unreviewed flagged transactions.
     */
    @Transactional(readOnly = true)
    public List<FlaggedTransactionDTO> getUnreviewedFlaggedTransactions() {
        return flaggedTransactionRepository.findByReviewedFalse()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get flagged transactions for a specific account.
     */
    @Transactional(readOnly = true)
    public List<FlaggedTransactionDTO> getFlaggedTransactionsByAccount(Long accountId) {
        return flaggedTransactionRepository.findFlaggedTransactionsByAccount(accountId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Mark a flagged transaction as reviewed.
     */
    public FlaggedTransactionDTO markAsReviewed(Long flaggedTransactionId, String reviewNotes) {
        FlaggedTransaction flagged = flaggedTransactionRepository.findById(flaggedTransactionId)
                .orElseThrow(() -> new ResourceNotFoundException("FlaggedTransaction", "id", flaggedTransactionId));

        flagged.setReviewed(true);
        flagged.setReviewNotes(reviewNotes);
        FlaggedTransaction updated = flaggedTransactionRepository.save(flagged);

        log.info("Flagged transaction {} marked as reviewed", flaggedTransactionId);
        return mapToDTO(updated);
    }

    /**
     * Get a specific flagged transaction.
     */
    @Transactional(readOnly = true)
    public FlaggedTransactionDTO getFlaggedTransaction(Long id) {
        FlaggedTransaction flagged = flaggedTransactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FlaggedTransaction", "id", id));
        return mapToDTO(flagged);
    }

    private FlaggedTransactionDTO mapToDTO(FlaggedTransaction flagged) {
        return FlaggedTransactionDTO.builder()
                .id(flagged.getId())
                .transactionId(flagged.getTransaction().getTransactionId())
                .accountNumber(flagged.getTransaction().getBankAccount().getAccountNumber())
                .amount(flagged.getTransaction().getAmount())
                .fraudReason(flagged.getFraudReason())
                .reviewed(flagged.getReviewed())
                .reviewNotes(flagged.getReviewNotes())
                .createdAt(flagged.getCreatedAt())
                .updatedAt(flagged.getUpdatedAt())
                .build();
    }
}
