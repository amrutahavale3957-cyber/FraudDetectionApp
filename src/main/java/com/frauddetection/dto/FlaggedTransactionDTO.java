package com.frauddetection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlaggedTransactionDTO {

    private Long id;
    private String transactionId;
    private String accountNumber;
    private BigDecimal amount;
    private String fraudReason;
    private Boolean reviewed;
    private String reviewNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
