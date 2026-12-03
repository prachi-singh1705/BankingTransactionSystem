
package com.banking.system.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HealthControllerTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private HealthController healthController;

    @Test
    void healthCheckShouldReturnApplicationStatus() {

        Map<String, String> response = healthController.healthCheck();

        assertEquals("UP", response.get("status"));
        assertEquals(
                "Banking Transaction System",
                response.get("application")
        );

        assertEquals(2, response.size());
    }

    @Test
    void databaseCheckShouldReturnDatabaseDetails() {

        Map<String, Object> databaseDetails = Map.of(
                "database", "banking_db",
                "server_time", "2026-12-02 19:00:00"
        );

        when(jdbcTemplate.queryForMap(
                "SELECT current_database() AS database, current_timestamp AS server_time"
        )).thenReturn(databaseDetails);

        Map<String, Object> response = healthController.databaseCheck();

        assertEquals("banking_db", response.get("database"));
        assertEquals(
                "2026-12-02 19:00:00",
                response.get("server_time")
        );

        verify(jdbcTemplate).queryForMap(
                "SELECT current_database() AS database, current_timestamp AS server_time"
        );
    }
}
