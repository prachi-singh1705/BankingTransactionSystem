
package com.banking.system.controller;

import com.banking.system.model.Account;
import com.banking.system.service.AccountService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    @Test
    void createAccountShouldReturnCreatedResponse() {

        Account account = mock(Account.class);

        when(accountService.createAccount(account))
                .thenReturn(account);

        ResponseEntity<Account> response =
                accountController.createAccount(account);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(account, response.getBody());

        verify(accountService).createAccount(account);
    }

    @Test
    void getCustomerAccountsShouldReturnAccountsList() {

        Long customerId = 1L;

        Account account1 = mock(Account.class);
        Account account2 = mock(Account.class);

        List<Account> accounts = List.of(account1, account2);

        when(accountService.getAccountsByCustomerId(customerId))
                .thenReturn(accounts);

        ResponseEntity<List<Account>> response =
                accountController.getCustomerAccounts(customerId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        assertSame(accounts, response.getBody());

        verify(accountService).getAccountsByCustomerId(customerId);
    }
}
