
package com.banking.system.service;

import com.banking.system.model.BulkTransactionRequest;
import com.banking.system.repository.FailedTransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FailedTransactionServiceTest {

    @Mock
    private FailedTransactionRepository failedTransactionRepository;

    private FailedTransactionService failedTransactionService;

    @BeforeEach
    void setUp() {
        failedTransactionService =
                new FailedTransactionService(failedTransactionRepository);
    }

    @Test
    void recordFailedWithdrawalShouldSaveFailureAndAudit() {

        UUID transactionId = UUID.randomUUID();
        Long accountId = 101L;
        BigDecimal amount = new BigDecimal("500.00");
        String reason = "Insufficient balance";

        failedTransactionService.recordFailedWithdrawal(
                transactionId, accountId, amount, reason
        );

        verify(failedTransactionRepository).saveFailedTransaction(
                transactionId,
                accountId,
                null,
                "WITHDRAWAL",
                amount,
                reason
        );

        verify(failedTransactionRepository).saveAudit(
                eq(transactionId),
                eq("WITHDRAWAL_REJECTED"),
                eq("FAILED"),
                eq(reason),
                anyString()
        );
    }

    @Test
    void recordFailedTransferShouldSaveFailureAndAudit() {

        UUID transactionId = UUID.randomUUID();
        Long fromAccountId = 101L;
        Long toAccountId = 202L;
        BigDecimal amount = new BigDecimal("1000.00");
        String reason = "Insufficient balance";

        failedTransactionService.recordFailedTransfer(
                transactionId,
                fromAccountId,
                toAccountId,
                amount,
                reason
        );

        verify(failedTransactionRepository).saveFailedTransaction(
                transactionId,
                fromAccountId,
                toAccountId,
                "TRANSFER",
                amount,
                reason
        );

        verify(failedTransactionRepository).saveAudit(
                eq(transactionId),
                eq("TRANSFER_REJECTED"),
                eq("FAILED"),
                eq(reason),
                anyString()
        );
    }

    @Test
    void recordBulkFailedWithdrawalShouldSaveFailureAndAudit() {

        UUID transactionId = UUID.randomUUID();

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("WITHDRAWAL");
        request.setTransactionId(transactionId);
        request.setAccountId(101L);
        request.setAmount(new BigDecimal("500.00"));

        String reason = "Insufficient balance";

        failedTransactionService.recordBulkFailedTransaction(
                request, reason
        );

        verify(failedTransactionRepository).saveFailedTransaction(
                transactionId,
                101L,
                null,
                "WITHDRAWAL",
                new BigDecimal("500.00"),
                reason
        );

        verify(failedTransactionRepository).saveAudit(
                eq(transactionId),
                eq("WITHDRAWAL_REJECTED"),
                eq("FAILED"),
                eq(reason),
                anyString()
        );
    }

    @Test
    void recordBulkFailedTransferShouldSaveFailureAndAudit() {

        UUID transactionId = UUID.randomUUID();

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("TRANSFER");
        request.setTransactionId(transactionId);
        request.setFromAccountId(101L);
        request.setToAccountId(202L);
        request.setAmount(new BigDecimal("1000.00"));

        String reason = "Account blocked";

        failedTransactionService.recordBulkFailedTransaction(
                request, reason
        );

        verify(failedTransactionRepository).saveFailedTransaction(
                transactionId,
                101L,
                202L,
                "TRANSFER",
                new BigDecimal("1000.00"),
                reason
        );

        verify(failedTransactionRepository).saveAudit(
                eq(transactionId),
                eq("TRANSFER_REJECTED"),
                eq("FAILED"),
                eq(reason),
                anyString()
        );
    }

    @Test
    void recordBulkFailedTransactionShouldHandleLowercaseTransactionType() {

        UUID transactionId = UUID.randomUUID();

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("withdrawal");
        request.setTransactionId(transactionId);
        request.setAccountId(101L);
        request.setAmount(new BigDecimal("300.00"));

        failedTransactionService.recordBulkFailedTransaction(
                request, "Insufficient balance"
        );

        verify(failedTransactionRepository).saveFailedTransaction(
                transactionId,
                101L,
                null,
                "WITHDRAWAL",
                new BigDecimal("300.00"),
                "Insufficient balance"
        );
    }

    @Test
    void recordBulkFailedTransactionShouldThrowExceptionForUnsupportedType() {

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("DEPOSIT");
        request.setTransactionId(UUID.randomUUID());
        request.setAmount(new BigDecimal("500.00"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> failedTransactionService.recordBulkFailedTransaction(
                        request, "Some failure"
                )
        );

        assertEquals(
                "Unsupported failed transaction type",
                exception.getMessage()
        );

        verifyNoInteractions(failedTransactionRepository);
    }


@Test
void recordBulkFailedTransferShouldHandleLowercaseTransactionType() {

    UUID transactionId = UUID.randomUUID();

    BulkTransactionRequest request = new BulkTransactionRequest();
    request.setTransactionType("transfer");
    request.setTransactionId(transactionId);
    request.setFromAccountId(101L);
    request.setToAccountId(202L);
    request.setAmount(new BigDecimal("700.00"));

    failedTransactionService.recordBulkFailedTransaction(
            request, "Transfer rejected"
    );

    verify(failedTransactionRepository).saveFailedTransaction(
            transactionId,
            101L,
            202L,
            "TRANSFER",
            new BigDecimal("700.00"),
            "Transfer rejected"
    );

    verify(failedTransactionRepository).saveAudit(
            eq(transactionId),
            eq("TRANSFER_REJECTED"),
            eq("FAILED"),
            eq("Transfer rejected"),
            anyString()
    );
}

@Test
void recordBulkFailedTransactionShouldThrowExceptionWhenTypeIsNull() {

    BulkTransactionRequest request = new BulkTransactionRequest();
    request.setTransactionType(null);

    assertThrows(
            NullPointerException.class,
            () -> failedTransactionService.recordBulkFailedTransaction(
                    request, "Some failure"
            )
    );

    verifyNoInteractions(failedTransactionRepository);
}

@Test
void recordBulkFailedTransactionShouldNotSaveAuditWhenFailureSaveThrows() {

    UUID transactionId = UUID.randomUUID();

    BulkTransactionRequest request = new BulkTransactionRequest();
    request.setTransactionType("WITHDRAWAL");
    request.setTransactionId(transactionId);
    request.setAccountId(101L);
    request.setAmount(new BigDecimal("500.00"));

    doThrow(new RuntimeException("Database error"))
            .when(failedTransactionRepository)
            .saveFailedTransaction(
                    transactionId,
                    101L,
                    null,
                    "WITHDRAWAL",
                    new BigDecimal("500.00"),
                    "Some failure"
            );

    assertThrows(
            RuntimeException.class,
            () -> failedTransactionService.recordBulkFailedTransaction(
                    request, "Some failure"
            )
    );

    verify(failedTransactionRepository, never()).saveAudit(
            any(), anyString(), anyString(), anyString(), anyString()
    );
}

}
