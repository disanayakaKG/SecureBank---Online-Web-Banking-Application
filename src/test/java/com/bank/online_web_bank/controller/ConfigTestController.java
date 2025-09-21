package com.bank.online_web_bank.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@RestController
public class ConfigTestController {
    
    @Value("${spring.datasource.url}")
    private String dbUrl;
    
    @Value("${app.banking.default-currency}")
    private String defaultCurrency;
    
    private final DataSource dataSource;
    
    public ConfigTestController(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    
    @GetMapping("/config-test")
    public Map<String, Object> testConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("database_url", dbUrl);
        config.put("default_currency", defaultCurrency);
        
        // Test database connection
        try (Connection connection = dataSource.getConnection()) {
            config.put("database_connection", "SUCCESS");
            config.put("database_name", connection.getCatalog());
        } catch (Exception e) {
            config.put("database_connection", "FAILED: " + e.getMessage());
        }
        
        return config;
    }
}