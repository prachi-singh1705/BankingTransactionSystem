
package com.banking.system.service;

import com.banking.system.model.BankTransaction;
import com.banking.system.model.BulkTransactionRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentTransactionServiceTest {

    @Mock
    private TransactionService transactionService;

    @Mock
    private FailedTransactionService failedTransactionService;

    private ConcurrentTransactionService concurrentTransactionService;

    @BeforeEach
    void setUp() {
        concurrentTransactionService = new ConcurrentTransactionService(
                transactionService,
                failedTransactionService,
                Runnable::run
        );
    }

    @Test
    void testSuccessfulDeposit() {

        UUID transactionId = UUID.randomUUID();
        Long accountId = 1L;
        BigDecimal amount = new BigDecimal("1000.00");

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("DEPOSIT");
        request.setAccountId(accountId);
        request.setAmount(amount);
        request.setTransactionId(transactionId);

        BankTransaction transaction = mock(BankTransaction.class);

        when(transactionService.deposit(accountId, amount, transactionId))
                .thenReturn(transaction);

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("SUCCESS", results.get(0).get("status"));
        assertEquals(transactionId, results.get(0).get("transactionId"));
        assertEquals("Transaction processed successfully",
                results.get(0).get("message"));
        assertEquals(transaction, results.get(0).get("transaction"));
        assertNotNull(results.get(0).get("threadName"));

        verify(transactionService)
                .deposit(accountId, amount, transactionId);

    }

@Test
    void testSuccessfulWithdrawal() {

        UUID transactionId = UUID.randomUUID();
        Long accountId = 2L;
        BigDecimal amount = new BigDecimal("500.00");

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("WITHDRAWAL");
        request.setAccountId(accountId);
        request.setAmount(amount);
        request.setTransactionId(transactionId);

        BankTransaction transaction = mock(BankTransaction.class);

        when(transactionService.withdraw(accountId, amount, transactionId))
                .thenReturn(transaction);

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("SUCCESS", results.get(0).get("status"));
        assertEquals(transactionId, results.get(0).get("transactionId"));
        assertEquals(transaction, results.get(0).get("transaction"));

        verify(transactionService)
                .withdraw(accountId, amount, transactionId);
    }


    @Test
    void testSuccessfulTransfer() {

        UUID transactionId = UUID.randomUUID();
        Long fromAccountId = 1L;
        Long toAccountId = 2L;
        BigDecimal amount = new BigDecimal("750.00");

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("TRANSFER");
        request.setFromAccountId(fromAccountId);
        request.setToAccountId(toAccountId);
        request.setAmount(amount);
        request.setTransactionId(transactionId);

        BankTransaction transaction = mock(BankTransaction.class);

        when(transactionService.transfer(
                fromAccountId, toAccountId, amount, transactionId))
                .thenReturn(transaction);

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("SUCCESS", results.get(0).get("status"));
        assertEquals(transactionId, results.get(0).get("transactionId"));
        assertEquals(transaction, results.get(0).get("transaction"));

        verify(transactionService)
                .transfer(fromAccountId, toAccountId, amount, transactionId);
    }


    @Test
    void testUnsupportedTransactionType() {

        UUID transactionId = UUID.randomUUID();

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("INVALID");
        request.setTransactionId(transactionId);

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("FAILED", results.get(0).get("status"));
        assertEquals(transactionId, results.get(0).get("transactionId"));
        assertEquals("Unsupported transaction type",
                results.get(0).get("message"));

        verifyNoInteractions(transactionService);
        verifyNoInteractions(failedTransactionService);
    }


    @Test
    void testNullTransactionType() {

        UUID transactionId = UUID.randomUUID();

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType(null);
        request.setTransactionId(transactionId);

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("FAILED", results.get(0).get("status"));
        assertEquals("Transaction type is required",
                results.get(0).get("message"));

        verifyNoInteractions(transactionService);
        verifyNoInteractions(failedTransactionService);
    }


    @Test
    void testInsufficientBalanceWithdrawal() {

        UUID transactionId = UUID.randomUUID();
        Long accountId = 1L;
        BigDecimal amount = new BigDecimal("5000.00");

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("WITHDRAWAL");
        request.setAccountId(accountId);
        request.setAmount(amount);
        request.setTransactionId(transactionId);

        when(transactionService.withdraw(accountId, amount, transactionId))
                .thenThrow(new RuntimeException("Insufficient balance"));

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("FAILED", results.get(0).get("status"));
        assertEquals("Insufficient balance", results.get(0).get("message"));

        verify(failedTransactionService)
                .recordBulkFailedTransaction(request, "Insufficient balance");
    }



    @Test
    void testFailedTransactionRecordingError() {

        UUID transactionId = UUID.randomUUID();
        Long accountId = 1L;
        BigDecimal amount = new BigDecimal("5000.00");

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("WITHDRAWAL");
        request.setAccountId(accountId);
        request.setAmount(amount);
        request.setTransactionId(transactionId);

        when(transactionService.withdraw(accountId, amount, transactionId))
                .thenThrow(new RuntimeException("Insufficient balance"));

        doThrow(new RuntimeException("Database recording failed"))
                .when(failedTransactionService)
                .recordBulkFailedTransaction(request, "Insufficient balance");

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("FAILED", results.get(0).get("status"));
        assertEquals("Insufficient balance", results.get(0).get("message"));
        assertEquals("Database recording failed",
                results.get(0).get("recordingError"));
    }



    @Test
    void testEmptyBulkTransactions() {

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of())
                        .join();

        assertNotNull(results);
        assertTrue(results.isEmpty());

        verifyNoInteractions(transactionService);
        verifyNoInteractions(failedTransactionService);
    }



    @Test
    void testInsufficientBalanceTransfer() {

        UUID transactionId = UUID.randomUUID();
        Long fromAccountId = 1L;
        Long toAccountId = 2L;
        BigDecimal amount = new BigDecimal("5000.00");

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("TRANSFER");
        request.setFromAccountId(fromAccountId);
        request.setToAccountId(toAccountId);
        request.setAmount(amount);
        request.setTransactionId(transactionId);

        when(transactionService.transfer(
                fromAccountId, toAccountId, amount, transactionId))
                .thenThrow(new RuntimeException("Insufficient balance"));

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("FAILED", results.get(0).get("status"));
        assertEquals("Insufficient balance", results.get(0).get("message"));

        verify(failedTransactionService)
                .recordBulkFailedTransaction(request, "Insufficient balance");
    }



    @Test
    void testGeneralTransactionFailure() {

        UUID transactionId = UUID.randomUUID();
        Long accountId = 1L;
        BigDecimal amount = new BigDecimal("500.00");

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("DEPOSIT");
        request.setAccountId(accountId);
        request.setAmount(amount);
        request.setTransactionId(transactionId);

        when(transactionService.deposit(accountId, amount, transactionId))
                .thenThrow(new RuntimeException("Account not found"));

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("FAILED", results.get(0).get("status"));
        assertEquals("Account not found", results.get(0).get("message"));
        assertNotNull(results.get(0).get("threadName"));

        verifyNoInteractions(failedTransactionService);
    }


    @Test
    void testInsufficientBalanceWithNullTransactionId() {

        Long accountId = 1L;
        BigDecimal amount = new BigDecimal("5000.00");

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType("WITHDRAWAL");
        request.setAccountId(accountId);
        request.setAmount(amount);
        request.setTransactionId(null);

        when(transactionService.withdraw(accountId, amount, null))
                .thenThrow(new RuntimeException("Insufficient balance"));

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("FAILED", results.get(0).get("status"));
        assertEquals("Insufficient balance", results.get(0).get("message"));

        verify(failedTransactionService, never())
                .recordBulkFailedTransaction(any(), anyString());
    }


    @Test
    void testInsufficientBalanceWithNullTransactionType() {

        UUID transactionId = UUID.randomUUID();
        Long accountId = 1L;
        BigDecimal amount = new BigDecimal("5000.00");

        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setTransactionType(null);
        request.setAccountId(accountId);
        request.setAmount(amount);
        request.setTransactionId(transactionId);

        // Null transaction type fails before the withdrawal service is called.
        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(List.of(request))
                        .join();

        assertEquals(1, results.size());
        assertEquals("FAILED", results.get(0).get("status"));
        assertEquals("Transaction type is required",
                results.get(0).get("message"));

        verifyNoInteractions(transactionService);
        verifyNoInteractions(failedTransactionService);
    }



    @Test
    void testMultipleTransactionsInBulk() {

        UUID depositId = UUID.randomUUID();
        UUID withdrawalId = UUID.randomUUID();

        Long accountId = 1L;
        BigDecimal depositAmount = new BigDecimal("1000.00");
        BigDecimal withdrawalAmount = new BigDecimal("200.00");

        BulkTransactionRequest depositRequest = new BulkTransactionRequest();
        depositRequest.setTransactionType("DEPOSIT");
        depositRequest.setAccountId(accountId);
        depositRequest.setAmount(depositAmount);
        depositRequest.setTransactionId(depositId);

        BulkTransactionRequest withdrawalRequest = new BulkTransactionRequest();
        withdrawalRequest.setTransactionType("WITHDRAWAL");
        withdrawalRequest.setAccountId(accountId);
        withdrawalRequest.setAmount(withdrawalAmount);
        withdrawalRequest.setTransactionId(withdrawalId);

        BankTransaction depositTransaction = mock(BankTransaction.class);
        BankTransaction withdrawalTransaction = mock(BankTransaction.class);

        when(transactionService.deposit(accountId, depositAmount, depositId))
                .thenReturn(depositTransaction);

        when(transactionService.withdraw(accountId, withdrawalAmount, withdrawalId))
                .thenReturn(withdrawalTransaction);

        List<Map<String, Object>> results =
                concurrentTransactionService
                        .processBulkTransactions(
                                List.of(depositRequest, withdrawalRequest))
                        .join();

        assertEquals(2, results.size());

        assertEquals("SUCCESS", results.get(0).get("status"));
        assertEquals(depositId, results.get(0).get("transactionId"));

        assertEquals("SUCCESS", results.get(1).get("status"));
        assertEquals(withdrawalId, results.get(1).get("transactionId"));

        verify(transactionService)
                .deposit(accountId, depositAmount, depositId);

        verify(transactionService)
                .withdraw(accountId, withdrawalAmount, withdrawalId);
    }

@Test
void testInsufficientBalanceDepositShouldNotRecordFailedTransaction() {

    UUID transactionId = UUID.randomUUID();
    Long accountId = 1L;
    BigDecimal amount = new BigDecimal("5000.00");

    BulkTransactionRequest request = new BulkTransactionRequest();
    request.setTransactionType("DEPOSIT");
    request.setAccountId(accountId);
    request.setAmount(amount);
    request.setTransactionId(transactionId);

    when(transactionService.deposit(accountId, amount, transactionId))
            .thenThrow(new RuntimeException("Insufficient balance"));

    List<Map<String, Object>> results =
            concurrentTransactionService
                    .processBulkTransactions(List.of(request))
                    .join();

    assertEquals("FAILED", results.get(0).get("status"));
    assertEquals("Insufficient balance", results.get(0).get("message"));

    verifyNoInteractions(failedTransactionService);
}

@Test
void testInsufficientBalanceWhenTransactionTypeBecomesNull() {

    UUID transactionId = UUID.randomUUID();
    Long accountId = 1L;
    BigDecimal amount = new BigDecimal("5000.00");

    BulkTransactionRequest request = mock(BulkTransactionRequest.class);

    when(request.getTransactionId()).thenReturn(transactionId);
    when(request.getTransactionType())
            .thenReturn("WITHDRAWAL", null);
    when(request.getAccountId()).thenReturn(accountId);
    when(request.getAmount()).thenReturn(amount);

    when(transactionService.withdraw(accountId, amount, transactionId))
            .thenThrow(new RuntimeException("Insufficient balance"));

    List<Map<String, Object>> results =
            concurrentTransactionService
                    .processBulkTransactions(List.of(request))
                    .join();

    assertEquals("FAILED", results.get(0).get("status"));
    assertEquals("Insufficient balance", results.get(0).get("message"));

    verifyNoInteractions(failedTransactionService);
}

}
