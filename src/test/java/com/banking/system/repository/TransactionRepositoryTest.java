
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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private TransactionRepository transactionRepository;

    @Test
    void saveShouldInsertAndReturnTransaction() throws Exception {

        UUID transactionId = UUID.randomUUID();

        OffsetDateTime createdAt =
                OffsetDateTime.parse("2026-11-20T10:00:00+05:30");

        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionId(transactionId);
        transaction.setFromAccountId(1L);
        transaction.setToAccountId(2L);
        transaction.setTransactionType("TRANSFER");
        transaction.setAmount(new BigDecimal("1000.00"));
        transaction.setStatus("SUCCESS");
        transaction.setDescription("Test transfer");

        when(resultSet.getLong("id")).thenReturn(101L);

        when(resultSet.getObject("created_at", OffsetDateTime.class))
                .thenReturn(createdAt);

        when(jdbcTemplate.queryForObject(
                anyString(),
                any(RowMapper.class),
                any(Object[].class)
        )).thenAnswer(invocation -> {

            RowMapper<BankTransaction> mapper =
                    invocation.getArgument(1);

            return mapper.mapRow(resultSet, 0);
        });

        BankTransaction result =
                transactionRepository.save(transaction);

        assertNotNull(result);
        assertEquals(101L, result.getId());
        assertEquals(transactionId, result.getTransactionId());
        assertEquals(createdAt, result.getCreatedAt());
        assertEquals(new BigDecimal("1000.00"), result.getAmount());
        assertEquals("SUCCESS", result.getStatus());
    }


@Test
void findByTransactionIdShouldReturnTransactionWhenFound() throws Exception {

    UUID transactionId = UUID.randomUUID();

    OffsetDateTime createdAt =
            OffsetDateTime.parse("2026-11-20T10:00:00+05:30");

    when(resultSet.getLong("id")).thenReturn(101L);
    when(resultSet.getObject("transaction_id", UUID.class))
            .thenReturn(transactionId);
    when(resultSet.getObject("from_account_id")).thenReturn(1L);
    when(resultSet.getObject("to_account_id")).thenReturn(2L);
    when(resultSet.getString("transaction_type")).thenReturn("TRANSFER");
    when(resultSet.getBigDecimal("amount"))
            .thenReturn(new BigDecimal("1000.00"));
    when(resultSet.getString("status")).thenReturn("SUCCESS");
    when(resultSet.getString("description")).thenReturn("Test transfer");
    when(resultSet.getObject("created_at", OffsetDateTime.class))
            .thenReturn(createdAt);

    when(jdbcTemplate.query(
            anyString(),
            any(RowMapper.class),
            eq(transactionId)
    )).thenAnswer(invocation -> {

        RowMapper<BankTransaction> mapper = invocation.getArgument(1);

        return List.of(mapper.mapRow(resultSet, 0));
    });

    Optional<BankTransaction> result =
            transactionRepository.findByTransactionId(transactionId);

    assertTrue(result.isPresent());
    assertEquals(101L, result.get().getId());
    assertEquals(transactionId, result.get().getTransactionId());
    assertEquals(1L, result.get().getFromAccountId());
    assertEquals(2L, result.get().getToAccountId());
    assertEquals("TRANSFER", result.get().getTransactionType());
    assertEquals("SUCCESS", result.get().getStatus());
}

@Test
void findByTransactionIdShouldReturnEmptyWhenTransactionNotFound() {

    UUID transactionId = UUID.randomUUID();

    when(jdbcTemplate.query(
            anyString(),
            any(RowMapper.class),
            eq(transactionId)
    )).thenReturn(List.of());

    Optional<BankTransaction> result =
            transactionRepository.findByTransactionId(transactionId);

    assertTrue(result.isEmpty());
}

@Test
void findByAccountIdShouldReturnTransactionHistory() throws Exception {

    UUID transactionId = UUID.randomUUID();

    OffsetDateTime createdAt =
            OffsetDateTime.parse("2026-11-20T10:00:00+05:30");

    when(resultSet.getLong("id")).thenReturn(101L);
    when(resultSet.getObject("transaction_id", UUID.class))
            .thenReturn(transactionId);
    when(resultSet.getObject("from_account_id")).thenReturn(1L);
    when(resultSet.getObject("to_account_id")).thenReturn(2L);
    when(resultSet.getString("transaction_type")).thenReturn("TRANSFER");
    when(resultSet.getBigDecimal("amount"))
            .thenReturn(new BigDecimal("1000.00"));
    when(resultSet.getString("status")).thenReturn("SUCCESS");
    when(resultSet.getString("description")).thenReturn("Test transfer");
    when(resultSet.getObject("created_at", OffsetDateTime.class))
            .thenReturn(createdAt);

    when(jdbcTemplate.query(
            anyString(),
            any(RowMapper.class),
            eq(1L),
            eq(1L)
    )).thenAnswer(invocation -> {

        RowMapper<BankTransaction> mapper = invocation.getArgument(1);

        return List.of(mapper.mapRow(resultSet, 0));
    });

    List<BankTransaction> result =
            transactionRepository.findByAccountId(1L);

    assertEquals(1, result.size());
    assertEquals(101L, result.get(0).getId());
    assertEquals(1L, result.get(0).getFromAccountId());
    assertEquals(2L, result.get(0).getToAccountId());
    assertEquals("SUCCESS", result.get(0).getStatus());
}

@Test
void findByAccountIdShouldReturnEmptyListWhenNoTransactionsExist() {

    when(jdbcTemplate.query(
            anyString(),
            any(RowMapper.class),
            eq(999L),
            eq(999L)
    )).thenReturn(List.of());

    List<BankTransaction> result =
            transactionRepository.findByAccountId(999L);

    assertTrue(result.isEmpty());
}
}
