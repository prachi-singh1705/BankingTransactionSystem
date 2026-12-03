
package com.banking.system.repository;

import com.banking.system.model.Customer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private java.sql.ResultSet resultSet;

    @InjectMocks
    private CustomerRepository customerRepository;

    @Test
    void saveShouldInsertAndReturnCustomer() throws Exception {

        OffsetDateTime createdAt =
                OffsetDateTime.parse("2026-11-20T10:00:00+05:30");

        Customer customer = new Customer();
        customer.setFullName("Test Customer");
        customer.setEmail("test@example.com");
        customer.setPhone("9876543210");

        when(resultSet.getLong("customer_id")).thenReturn(101L);

        when(resultSet.getObject("created_at", OffsetDateTime.class))
                .thenReturn(createdAt);

        when(jdbcTemplate.queryForObject(
                anyString(),
                any(RowMapper.class),
                any(Object[].class)
        )).thenAnswer(invocation -> {

            RowMapper<Customer> mapper = invocation.getArgument(1);

            return mapper.mapRow(resultSet, 0);
        });

        Customer result = customerRepository.save(customer);

        assertNotNull(result);
        assertEquals(101L, result.getCustomerId());
        assertEquals("Test Customer", result.getFullName());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("9876543210", result.getPhone());
        assertEquals(createdAt, result.getCreatedAt());
    }

    @Test
    void findByIdShouldReturnCustomerWhenFound() throws Exception {

        OffsetDateTime createdAt =
                OffsetDateTime.parse("2026-11-20T10:00:00+05:30");

        when(resultSet.getLong("customer_id")).thenReturn(101L);
        when(resultSet.getString("full_name"))
                .thenReturn("Test Customer");
        when(resultSet.getString("email"))
                .thenReturn("test@example.com");
        when(resultSet.getString("phone"))
                .thenReturn("9876543210");

        when(resultSet.getObject("created_at", OffsetDateTime.class))
                .thenReturn(createdAt);

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq(101L)
        )).thenAnswer(invocation -> {

            RowMapper<Customer> mapper = invocation.getArgument(1);

            return List.of(mapper.mapRow(resultSet, 0));
        });

        Optional<Customer> result = customerRepository.findById(101L);

        assertTrue(result.isPresent());

        Customer customer = result.get();

        assertEquals(101L, customer.getCustomerId());
        assertEquals("Test Customer", customer.getFullName());
        assertEquals("test@example.com", customer.getEmail());
        assertEquals("9876543210", customer.getPhone());
        assertEquals(createdAt, customer.getCreatedAt());
    }

    @Test
    void findByIdShouldReturnEmptyWhenCustomerNotFound() {

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq(999L)
        )).thenReturn(List.of());

        Optional<Customer> result = customerRepository.findById(999L);

        assertTrue(result.isEmpty());
    }
}
