
package com.banking.system.service;

import com.banking.system.model.Customer;
import com.banking.system.repository.CustomerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(customerRepository);
    }

    @Test
    void registerCustomerShouldSaveCustomerSuccessfully() {

        Customer customer = new Customer();
        customer.setFullName("Prachi Singh");
        customer.setEmail("prachi@example.com");
        customer.setPhone("9876543210");

        when(customerRepository.save(customer))
                .thenReturn(customer);

        Customer result = customerService.registerCustomer(customer);

        assertNotNull(result);
        assertEquals("Prachi Singh", result.getFullName());
        assertEquals("prachi@example.com", result.getEmail());

        verify(customerRepository).save(customer);
    }

    @Test
    void registerCustomerShouldTrimCustomerName() {

        Customer customer = new Customer();
        customer.setFullName("  Prachi Singh  ");

        when(customerRepository.save(customer))
                .thenReturn(customer);

        Customer result = customerService.registerCustomer(customer);

        assertEquals("Prachi Singh", result.getFullName());

        verify(customerRepository).save(customer);
    }

    @Test
    void registerCustomerShouldThrowExceptionWhenNameIsNull() {

        Customer customer = new Customer();
        customer.setFullName(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(customer)
        );

        assertEquals("Customer name is required", exception.getMessage());

        verifyNoInteractions(customerRepository);
    }

    @Test
    void registerCustomerShouldThrowExceptionWhenNameIsBlank() {

        Customer customer = new Customer();
        customer.setFullName("   ");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(customer)
        );

        assertEquals("Customer name is required", exception.getMessage());

        verifyNoInteractions(customerRepository);
    }

    @Test
    void getCustomerByIdShouldReturnCustomerWhenFound() {

        Customer customer = new Customer();
        customer.setCustomerId(1L);
        customer.setFullName("Prachi Singh");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Optional<Customer> result =
                customerService.getCustomerById(1L);

        assertTrue(result.isPresent());
        assertEquals("Prachi Singh", result.get().getFullName());

        verify(customerRepository).findById(1L);
    }

    @Test
    void getCustomerByIdShouldReturnEmptyWhenCustomerNotFound() {

        when(customerRepository.findById(10L))
                .thenReturn(Optional.empty());

        Optional<Customer> result =
                customerService.getCustomerById(10L);

        assertTrue(result.isEmpty());

        verify(customerRepository).findById(10L);
    }

    @Test
    void getCustomerByIdShouldThrowExceptionWhenIdIsNull() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.getCustomerById(null)
        );

        assertEquals("Invalid customer ID", exception.getMessage());

        verifyNoInteractions(customerRepository);
    }

    @Test
    void getCustomerByIdShouldThrowExceptionWhenIdIsZero() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.getCustomerById(0L)
        );

        assertEquals("Invalid customer ID", exception.getMessage());

        verifyNoInteractions(customerRepository);
    }
}
