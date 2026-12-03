
package com.banking.system.controller;

import com.banking.system.model.Customer;
import com.banking.system.service.CustomerService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private CustomerController customerController;

    @Test
    void registerCustomerShouldReturnCreatedResponse() {

        Customer customer = new Customer();

        when(customerService.registerCustomer(customer))
                .thenReturn(customer);

        ResponseEntity<Customer> response =
                customerController.registerCustomer(customer);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(customer, response.getBody());

        verify(customerService).registerCustomer(customer);
    }

    @Test
    void getCustomerShouldReturnCustomerWhenFound() {

        Long customerId = 1L;
        Customer customer = new Customer();

        when(customerService.getCustomerById(customerId))
                .thenReturn(Optional.of(customer));

        ResponseEntity<?> response =
                customerController.getCustomer(customerId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(customer, response.getBody());

        verify(customerService).getCustomerById(customerId);
    }

    @Test
    void getCustomerShouldReturnNotFoundWhenCustomerDoesNotExist() {

        Long customerId = 999L;

        when(customerService.getCustomerById(customerId))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                customerController.getCustomer(customerId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(
                "Customer not found",
                ((java.util.Map<?, ?>) response.getBody()).get("message")
        );

        verify(customerService).getCustomerById(customerId);
    }
}
