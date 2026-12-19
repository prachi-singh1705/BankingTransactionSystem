
package com.banking.system.service;

import com.banking.system.model.Account;
import com.banking.system.model.BankTransaction;
import com.banking.system.repository.AccountRepository;
import com.banking.system.repository.TransactionRepository;
import com.banking.system.repository.FailedTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;



@Service
public class TransactionService {
    private static final Logger logger =
        LoggerFactory.getLogger(TransactionService.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final FailedTransactionRepository failedTransactionRepository;

    public TransactionService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            FailedTransactionRepository failedTransactionRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.failedTransactionRepository = failedTransactionRepository;
    }

    // Deposit money into an account
    @Transactional
    public BankTransaction deposit(
            Long accountId,
            BigDecimal amount,
            UUID transactionId) {

        validateTransaction(amount, transactionId);
        checkDuplicateTransaction(transactionId);

        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        checkDuplicateTransaction(transactionId);
        validateActiveAccount(account);

        BigDecimal newBalance = account.getBalance().add(amount);

        accountRepository.updateBalance(accountId, newBalance);

        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionId(transactionId);
        transaction.setToAccountId(accountId);
        transaction.setTransactionType("DEPOSIT");
        transaction.setAmount(amount);
        transaction.setStatus("SUCCESS");
        transaction.setDescription("Money deposited");

        BankTransaction savedTransaction =
            transactionRepository.save(transaction);

        recordSuccessfulAudit(transactionId, "DEPOSIT_COMPLETED");

        logger.info("Deposit successful | Transaction ID: {} | Account ID: {} | Amount: {}",
        transactionId, accountId, amount);

        return savedTransaction;
    }

    // Withdraw money from an account
    @Transactional
    public BankTransaction withdraw(
            Long accountId,
            BigDecimal amount,
            UUID transactionId) {

        validateTransaction(amount, transactionId);
        checkDuplicateTransaction(transactionId);

        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        checkDuplicateTransaction(transactionId);
        validateActiveAccount(account);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);

        accountRepository.updateBalance(accountId, newBalance);

        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionId(transactionId);
        transaction.setFromAccountId(accountId);
        transaction.setTransactionType("WITHDRAWAL");
        transaction.setAmount(amount);
        transaction.setStatus("SUCCESS");
        transaction.setDescription("Money withdrawn");

        BankTransaction savedTransaction =
            transactionRepository.save(transaction);

        recordSuccessfulAudit(transactionId, "WITHDRAWAL_COMPLETED");

        logger.info("Withdrawal successful | Transaction ID: {} | Account ID: {} | Amount: {}",
        transactionId, accountId, amount);

        return savedTransaction;
    }

    // Transfer money between two accounts
    @Transactional
    public BankTransaction transfer(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            UUID transactionId) {

        validateTransaction(amount, transactionId);
        checkDuplicateTransaction(transactionId);

        if (fromAccountId == null || toAccountId == null) {
            throw new IllegalArgumentException("Account IDs are required");
        }

        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException(
                    "Cannot transfer money to the same account");
        }

        // Lock both accounts in ascending account ID order
        List<Account> accounts =
                accountRepository.findAccountsForTransfer(
                        fromAccountId, toAccountId);

        if (accounts.size() != 2) {
            throw new IllegalArgumentException("Account not found");
        }

        checkDuplicateTransaction(transactionId);

        Account sender = accounts.stream()
                .filter(a -> a.getAccountId().equals(fromAccountId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Sender account not found"));

        Account receiver = accounts.stream()
                .filter(a -> a.getAccountId().equals(toAccountId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Receiver account not found"));

        validateActiveAccount(sender);
        validateActiveAccount(receiver);

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        // Calculate updated balances
        BigDecimal senderBalance =
                sender.getBalance().subtract(amount);

        BigDecimal receiverBalance =
                receiver.getBalance().add(amount);

        // Update both accounts in the same database transaction
        accountRepository.updateBalance(fromAccountId, senderBalance);
        accountRepository.updateBalance(toAccountId, receiverBalance);

        // Save transfer history
        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionId(transactionId);
        transaction.setFromAccountId(fromAccountId);
        transaction.setToAccountId(toAccountId);
        transaction.setTransactionType("TRANSFER");
        transaction.setAmount(amount);
        transaction.setStatus("SUCCESS");
        transaction.setDescription("Money transferred successfully");

        BankTransaction savedTransaction =
            transactionRepository.save(transaction);

        recordSuccessfulAudit(transactionId, "TRANSFER_COMPLETED");

        logger.info("Transfer successful | Transaction ID: {} | From Account: {} | To Account: {} | Amount: {}",
        transactionId, fromAccountId, toAccountId, amount);

        return savedTransaction;
    }
    // Record successful transaction audit
    private void recordSuccessfulAudit(
        UUID transactionId,
        String eventType) {

    failedTransactionRepository.saveAudit(
            transactionId,
            eventType,
            "SUCCESS",
            null,
            Thread.currentThread().getName()
    );
}

    // Get successful and failed transaction history for an account
    public List<BankTransaction> getAccountTransactionHistory(
            Long accountId) {

        if (accountId == null || accountId <= 0) {
            throw new IllegalArgumentException("Invalid account ID");
        }

        // Check account existence without locking its row
        accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        // Fetch successful transactions
        List<BankTransaction> transactions =
                new ArrayList<>(
                        transactionRepository.findByAccountId(accountId)
                );

        // Fetch failed transactions
        List<BankTransaction> failedTransactions =
                failedTransactionRepository.findFailedByAccountId(accountId);

        // Combine both lists
        transactions.addAll(failedTransactions);

        // Sort newest transactions first
        transactions.sort(
                Comparator.comparing(
                        BankTransaction::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                )
        );

        return transactions;
    }

    // Check duplicate transaction ID
     private void checkDuplicateTransaction(UUID transactionId) {

    boolean existsInSuccessfulTransactions =
            transactionRepository.findByTransactionId(transactionId).isPresent();

    boolean existsInFailedTransactions =
            failedTransactionRepository.existsByTransactionId(transactionId);

    if (existsInSuccessfulTransactions || existsInFailedTransactions) {
        logger.warn("Duplicate transaction rejected | Transaction ID: {}", transactionId);
        throw new IllegalArgumentException("Duplicate transaction ID");
    }
}

    // Validate transaction amount and ID
    private void validateTransaction(
            BigDecimal amount,
            UUID transactionId) {

        if (transactionId == null) {
            throw new IllegalArgumentException("Transaction ID is required");
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }
    }

    // Validate account status
    private void validateActiveAccount(Account account) {

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException("Account is not active");
        }
    }
}
