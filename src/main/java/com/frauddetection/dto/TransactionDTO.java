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
public class TransactionDTO {

    private Long id;
    private String transactionId;
    private String accountNumber;
    private BigDecimal amount;
    private String transactionType; // DEBIT or CREDIT
    private String deviceId;
    private String location;
    private String status; // PENDING, COMPLETED, FAILED
    private LocalDateTime createdAt;

}
