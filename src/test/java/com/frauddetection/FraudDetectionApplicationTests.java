package com.frauddetection;

import com.frauddetection.entity.Transaction;
import com.frauddetection.repository.TransactionRepository;
import com.frauddetection.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FraudDetectionApplicationTests {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionService transactionService;

    @Test
    void contextLoads() {
        assertNotNull(transactionRepository);
        assertNotNull(transactionService);
    }

    @Test
    void testTransactionEntity() {
        Transaction transaction = Transaction.builder()
                .transactionId("TXN001")
                .userId("USER001")
                .amount(new BigDecimal("100.00"))
                .merchantId("MERCH001")
                .status("COMPLETED")
                .isFraud(false)
                .build();

        assertNotNull(transaction);
        assertEquals("TXN001", transaction.getTransactionId());
        assertEquals(new BigDecimal("100.00"), transaction.getAmount());
    }

}
