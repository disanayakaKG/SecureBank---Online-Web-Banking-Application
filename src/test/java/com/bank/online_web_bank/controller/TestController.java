package com.bank.online_web_bank.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    
    @GetMapping("/test")
    public String home() {
        return "Online Banking Application is running!";
    }
    
    @GetMapping("/health")
    public String health() {
        return "Application is healthy!";
    }
}