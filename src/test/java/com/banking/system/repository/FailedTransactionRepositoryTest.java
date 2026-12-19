
package com.banking.system.repository;

import com.banking.system.model.BankTransaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class FailedTransactionRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private FailedTransactionRepository failedTransactionRepository;

    @Test
    void saveFailedTransactionShouldInsertRecord() {

        UUID transactionId = UUID.randomUUID();

        failedTransactionRepository.saveFailedTransaction(
                transactionId,
                1L,
                2L,
                "TRANSFER",
                new BigDecimal("1000.00"),
                "Insufficient balance"
        );

        verify(jdbcTemplate).update(
                contains("INSERT INTO failed_transaction"),
                eq(transactionId),
                eq(1L),
                eq(2L),
                eq("TRANSFER"),
                eq(new BigDecimal("1000.00")),
                eq("Insufficient balance")
        );
    }

    @Test
    void saveAuditShouldInsertAuditRecord() {

        UUID transactionId = UUID.randomUUID();

        failedTransactionRepository.saveAudit(
                transactionId,
                "TRANSFER",
                "FAILED",
                "Insufficient balance",
                "pool-1-thread-1"
        );

        verify(jdbcTemplate).update(
                contains("INSERT INTO transaction_audit"),
                eq(transactionId),
                eq("TRANSFER"),
                eq("FAILED"),
                eq("Insufficient balance"),
                eq("pool-1-thread-1")
        );
    }

    @Test
    void findFailedByAccountIdShouldReturnFailedTransactions()
            throws Exception {

        UUID transactionId = UUID.randomUUID();

        OffsetDateTime createdAt =
                OffsetDateTime.parse("2026-11-20T10:00:00+05:30");

        when(resultSet.getLong("failed_id")).thenReturn(101L);

        when(resultSet.getObject("transaction_id", UUID.class))
                .thenReturn(transactionId);

        when(resultSet.getObject("from_account_id")).thenReturn(1L);
        when(resultSet.getObject("to_account_id")).thenReturn(2L);

        when(resultSet.getString("transaction_type"))
                .thenReturn("TRANSFER");

        when(resultSet.getBigDecimal("amount"))
                .thenReturn(new BigDecimal("1000.00"));

        when(resultSet.getString("failure_reason"))
                .thenReturn("Insufficient balance");

        when(resultSet.getObject("created_at", OffsetDateTime.class))
                .thenReturn(createdAt);

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq(1L),
                eq(1L)
        )).thenAnswer(invocation -> {

            RowMapper<BankTransaction> mapper =
                    invocation.getArgument(1);

            return List.of(mapper.mapRow(resultSet, 0));
        });

        List<BankTransaction> result =
                failedTransactionRepository.findFailedByAccountId(1L);

        assertEquals(1, result.size());

        BankTransaction transaction = result.get(0);

        assertEquals(101L, transaction.getId());
        assertEquals(transactionId, transaction.getTransactionId());
        assertEquals(1L, transaction.getFromAccountId());
        assertEquals(2L, transaction.getToAccountId());
        assertEquals("TRANSFER", transaction.getTransactionType());
        assertEquals(new BigDecimal("1000.00"), transaction.getAmount());
        assertEquals("FAILED", transaction.getStatus());
        assertEquals("Insufficient balance", transaction.getDescription());
        assertEquals(createdAt, transaction.getCreatedAt());
    }

    @Test
    void findFailedByAccountIdShouldReturnEmptyListWhenNoRecordsExist() {

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq(999L),
                eq(999L)
        )).thenReturn(List.of());

        List<BankTransaction> result =
                failedTransactionRepository.findFailedByAccountId(999L);

        assertTrue(result.isEmpty());
    }

@Test
void existsByTransactionIdShouldReturnTrueWhenRecordExists() {
    UUID transactionId = UUID.randomUUID();

    when(jdbcTemplate.queryForObject(
            anyString(),
            eq(Boolean.class),
            eq(transactionId)
    )).thenReturn(true);

    assertTrue(failedTransactionRepository.existsByTransactionId(transactionId));
}

@Test
void existsByTransactionIdShouldReturnFalseWhenRecordDoesNotExist() {
    UUID transactionId = UUID.randomUUID();

    when(jdbcTemplate.queryForObject(
            anyString(),
            eq(Boolean.class),
            eq(transactionId)
    )).thenReturn(false);

    assertFalse(failedTransactionRepository.existsByTransactionId(transactionId));
}
}
