
package com.banking.system.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConcurrentWithdrawalIntegrationTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long customerId;
    private Long accountId;

    private final UUID transactionId1 = UUID.randomUUID();
    private final UUID transactionId2 = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        String unique = UUID.randomUUID().toString();

        customerId = jdbcTemplate.queryForObject(
                """
                INSERT INTO customer (full_name, email, phone)
                VALUES (?, ?, ?)
                RETURNING customer_id
                """,
                Long.class,
                "Concurrency Test",
                "test-" + unique + "@example.com",
                "9" + unique.replace("-", "").substring(0, 10)
        );

        accountId = jdbcTemplate.queryForObject(
                """
                INSERT INTO account
                (customer_id, account_number, account_type, balance, status)
                VALUES (?, ?, 'SAVINGS', 10000.00, 'ACTIVE')
                RETURNING account_id
                """,
                Long.class,
                customerId,
                "TEST" + unique.replace("-", "").substring(0, 20)
        );
    }

    @Test
    void shouldAllowOnlyOneWithdrawalWhenTwoWithdrawalsRunConcurrently()
            throws Exception {

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Boolean> withdrawal1 = executor.submit(() -> {
                ready.countDown();
                start.await();

                try {
                    transactionService.withdraw(
                            accountId,
                            new BigDecimal("7000.00"),
                            transactionId1
                    );
                    return true;
                } catch (IllegalArgumentException exception) {
                    if ("Insufficient balance".equals(exception.getMessage())) {
                        return false;
                    }
                    throw exception;
                }
            });

            Future<Boolean> withdrawal2 = executor.submit(() -> {
                ready.countDown();
                start.await();

                try {
                    transactionService.withdraw(
                            accountId,
                            new BigDecimal("5000.00"),
                            transactionId2
                    );
                    return true;
                } catch (IllegalArgumentException exception) {
                    if ("Insufficient balance".equals(exception.getMessage())) {
                        return false;
                    }
                    throw exception;
                }
            });

            assertTrue(
                    ready.await(10, TimeUnit.SECONDS),
                    "Both withdrawal threads should be ready"
            );

            start.countDown();

            boolean result1 = withdrawal1.get(20, TimeUnit.SECONDS);
            boolean result2 = withdrawal2.get(20, TimeUnit.SECONDS);

            int successfulWithdrawals =
                    (result1 ? 1 : 0) + (result2 ? 1 : 0);

            assertEquals(
                    1,
                    successfulWithdrawals,
                    "Exactly one withdrawal should succeed"
            );

            BigDecimal finalBalance = jdbcTemplate.queryForObject(
                    "SELECT balance FROM account WHERE account_id = ?",
                    BigDecimal.class,
                    accountId
            );

            assertTrue(
                    finalBalance.compareTo(BigDecimal.ZERO) >= 0,
                    "Account balance must never become negative"
            );

            assertTrue(
                    finalBalance.compareTo(new BigDecimal("3000.00")) == 0
                    || finalBalance.compareTo(new BigDecimal("5000.00")) == 0,
                    "Final balance must be either 3000 or 5000"
            );

            Integer successfulTransactions = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(*)
                    FROM bank_transaction
                    WHERE from_account_id = ?
                    AND status = 'SUCCESS'
                    AND transaction_type = 'WITHDRAWAL'
                    """,
                    Integer.class,
                    accountId
            );

            assertEquals(1, successfulTransactions);

        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(
                    executor.awaitTermination(10, TimeUnit.SECONDS),
                    "Withdrawal threads should terminate"
            );
        }
    }

    @AfterEach
    void cleanUp() {
        if (accountId == null) {
            return;
        }

        jdbcTemplate.update(
                "DELETE FROM transaction_audit WHERE transaction_id IN (?, ?)",
                transactionId1, transactionId2
        );

        jdbcTemplate.update(
                "DELETE FROM bank_transaction WHERE transaction_id IN (?, ?)",
                transactionId1, transactionId2
        );

        jdbcTemplate.update(
                "DELETE FROM failed_transaction WHERE transaction_id IN (?, ?)",
                transactionId1, transactionId2
        );

        jdbcTemplate.update(
                "DELETE FROM account WHERE account_id = ?",
                accountId
        );

        jdbcTemplate.update(
                "DELETE FROM customer WHERE customer_id = ?",
                customerId
        );
    }
}
