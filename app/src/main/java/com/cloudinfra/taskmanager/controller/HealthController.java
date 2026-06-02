package com.cloudinfra.taskmanager.controller;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("application", "CloudTask Manager");
        response.put("timestamp", LocalDateTime.now());

        Map<String, Object> database = new LinkedHashMap<>();
        boolean databaseConnected = false;
        try (Connection connection = dataSource.getConnection()) {
            databaseConnected = connection.isValid(2);
            database.put("connected", databaseConnected);
            database.put("product", connection.getMetaData().getDatabaseProductName());
        } catch (Exception ex) {
            database.put("connected", false);
            database.put("error", ex.getMessage());
        }

        response.put("status", databaseConnected ? "UP" : "DEGRADED");
        response.put("database", database);
        return ResponseEntity.ok(response);
    }
}
