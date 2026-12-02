
package com.banking.system.service;

import java.util.List;

import com.banking.system.model.Account;
import com.banking.system.model.Customer;
import com.banking.system.repository.AccountRepository;
import com.banking.system.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(
                accountRepository,
                customerRepository
        );
    }

    @Test
    void createAccountShouldCreateSavingsAccountSuccessfully() {

        Account account = new Account();
        account.setCustomerId(1L);
        account.setAccountNumber("ACC1001");
        account.setAccountType("SAVINGS");
        account.setBalance(new BigDecimal("1000.00"));

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(mock(Customer.class)));

        when(accountRepository.save(account))
                .thenReturn(account);

        Account result = accountService.createAccount(account);

        assertNotNull(result);
        assertEquals("SAVINGS", result.getAccountType());
        assertEquals("ACTIVE", result.getStatus());
        assertEquals(new BigDecimal("1000.00"), result.getBalance());

        verify(customerRepository).findById(1L);
        verify(accountRepository).save(account);
    }

@Test
void createAccountShouldCreateCurrentAccountSuccessfully() {

    Account account = new Account();
    account.setCustomerId(2L);
    account.setAccountNumber("ACC1002");
    account.setAccountType("CURRENT");
    account.setBalance(new BigDecimal("5000.00"));

    when(customerRepository.findById(2L))
            .thenReturn(Optional.of(mock(Customer.class)));

    when(accountRepository.save(account))
            .thenReturn(account);

    Account result = accountService.createAccount(account);

    assertNotNull(result);
    assertEquals("CURRENT", result.getAccountType());
    assertEquals("ACTIVE", result.getStatus());
    assertEquals(new BigDecimal("5000.00"), result.getBalance());

    verify(customerRepository).findById(2L);
    verify(accountRepository).save(account);
}

@Test
void createAccountShouldThrowExceptionWhenCustomerIdIsNull() {

    Account account = new Account();
    account.setCustomerId(null);

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Invalid customer ID", exception.getMessage());

    verifyNoInteractions(customerRepository, accountRepository);
}

@Test
void createAccountShouldThrowExceptionWhenCustomerIdIsZero() {

    Account account = new Account();
    account.setCustomerId(0L);

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Invalid customer ID", exception.getMessage());

    verifyNoInteractions(customerRepository, accountRepository);
}


@Test
void createAccountShouldThrowExceptionWhenCustomerDoesNotExist() {

    Account account = new Account();
    account.setCustomerId(10L);

    when(customerRepository.findById(10L))
            .thenReturn(Optional.empty());

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Customer not found", exception.getMessage());
    verify(accountRepository, never()).save(any());
}

@Test
void createAccountShouldThrowExceptionWhenAccountTypeIsNull() {

    Account account = new Account();
    account.setCustomerId(1L);
    account.setAccountType(null);

    when(customerRepository.findById(1L))
            .thenReturn(Optional.of(mock(Customer.class)));

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Invalid account type", exception.getMessage());
    verifyNoInteractions(accountRepository);
}

@Test
void createAccountShouldThrowExceptionWhenAccountTypeIsInvalid() {

    Account account = new Account();
    account.setCustomerId(1L);
    account.setAccountType("FIXED");

    when(customerRepository.findById(1L))
            .thenReturn(Optional.of(mock(Customer.class)));

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Invalid account type", exception.getMessage());
    verifyNoInteractions(accountRepository);
}

@Test
void createAccountShouldThrowExceptionWhenAccountNumberIsNull() {

    Account account = new Account();
    account.setCustomerId(1L);
    account.setAccountType("SAVINGS");
    account.setAccountNumber(null);

    when(customerRepository.findById(1L))
            .thenReturn(Optional.of(mock(Customer.class)));

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Account number is required", exception.getMessage());
    verifyNoInteractions(accountRepository);
}

@Test
void createAccountShouldThrowExceptionWhenAccountNumberIsBlank() {

    Account account = new Account();
    account.setCustomerId(1L);
    account.setAccountType("SAVINGS");
    account.setAccountNumber("   ");

    when(customerRepository.findById(1L))
            .thenReturn(Optional.of(mock(Customer.class)));

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Account number is required", exception.getMessage());
    verifyNoInteractions(accountRepository);
}

@Test
void createAccountShouldThrowExceptionWhenBalanceIsNull() {

    Account account = new Account();
    account.setCustomerId(1L);
    account.setAccountType("SAVINGS");
    account.setAccountNumber("ACC1003");
    account.setBalance(null);

    when(customerRepository.findById(1L))
            .thenReturn(Optional.of(mock(Customer.class)));

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Invalid opening balance", exception.getMessage());
    verifyNoInteractions(accountRepository);
}

@Test
void createAccountShouldThrowExceptionWhenBalanceIsNegative() {

    Account account = new Account();
    account.setCustomerId(1L);
    account.setAccountType("SAVINGS");
    account.setAccountNumber("ACC1004");
    account.setBalance(new BigDecimal("-100.00"));

    when(customerRepository.findById(1L))
            .thenReturn(Optional.of(mock(Customer.class)));

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Invalid opening balance", exception.getMessage());
    verifyNoInteractions(accountRepository);
}

@Test
void getAccountsByCustomerIdShouldThrowExceptionWhenCustomerIdIsNull() {

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.getAccountsByCustomerId(null)
    );

    assertEquals("Invalid customer ID", exception.getMessage());
    verifyNoInteractions(accountRepository);
}

@Test
void getAccountsByCustomerIdShouldThrowExceptionWhenCustomerIdIsZero() {

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.getAccountsByCustomerId(0L)
    );

    assertEquals("Invalid customer ID", exception.getMessage());
    verifyNoInteractions(accountRepository);
}

@Test
void getAccountsByCustomerIdShouldReturnAccountsSuccessfully() {

    Account account = new Account();
    account.setAccountId(1L);
    account.setCustomerId(1L);
    account.setAccountNumber("ACC1005");
    account.setAccountType("SAVINGS");
    account.setBalance(new BigDecimal("2000.00"));

    List<Account> accounts = List.of(account);

    when(accountRepository.findByCustomerId(1L))
            .thenReturn(accounts);

    List<Account> result =
            accountService.getAccountsByCustomerId(1L);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals("ACC1005", result.get(0).getAccountNumber());

    verify(accountRepository).findByCustomerId(1L);
}

@Test
void createAccountShouldThrowExceptionWhenCustomerIdIsNegative() {

    Account account = new Account();
    account.setCustomerId(-1L);

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> accountService.createAccount(account)
    );

    assertEquals("Invalid customer ID", exception.getMessage());
    verifyNoInteractions(customerRepository, accountRepository);
}

@Test
void createAccountShouldConvertLowercaseAccountTypeToUppercase() {

    Account account = new Account();
    account.setCustomerId(1L);
    account.setAccountNumber("ACC1006");
    account.setAccountType("savings");
    account.setBalance(new BigDecimal("1000.00"));

    when(customerRepository.findById(1L))
            .thenReturn(Optional.of(mock(Customer.class)));

    when(accountRepository.save(account))
            .thenReturn(account);

    Account result = accountService.createAccount(account);

    assertEquals("SAVINGS", result.getAccountType());
    assertEquals("ACTIVE", result.getStatus());

    verify(accountRepository).save(account);
}

@Test
void createAccountShouldAllowZeroOpeningBalance() {

    Account account = new Account();
    account.setCustomerId(1L);
    account.setAccountNumber("ACC1007");
    account.setAccountType("SAVINGS");
    account.setBalance(BigDecimal.ZERO);

    when(customerRepository.findById(1L))
            .thenReturn(Optional.of(mock(Customer.class)));

    when(accountRepository.save(account))
            .thenReturn(account);

    Account result = accountService.createAccount(account);

    assertEquals(BigDecimal.ZERO, result.getBalance());
    assertEquals("ACTIVE", result.getStatus());

    verify(accountRepository).save(account);
}

@Test
void getAccountsByCustomerIdShouldReturnEmptyListWhenNoAccountsExist() {

    when(accountRepository.findByCustomerId(1L))
            .thenReturn(List.of());

    List<Account> result =
            accountService.getAccountsByCustomerId(1L);

    assertNotNull(result);
    assertTrue(result.isEmpty());

    verify(accountRepository).findByCustomerId(1L);
}

}
