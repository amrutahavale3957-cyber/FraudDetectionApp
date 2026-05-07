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
public class BankAccountDTO {

    private Long id;
    private String accountNumber;
    private Long customerId;
    private BigDecimal balance;
    private String status; // ACTIVE or FROZEN
    private LocalDateTime createdAt;

}
