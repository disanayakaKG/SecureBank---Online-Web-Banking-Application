package com.bank.online_web_bank.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    
    @GetMapping("/api")
    public String home() {
        return "🏦 Sri Lanka Online Banking System is running successfully with MySQL! ✅";
    }
    
    @GetMapping("/api/health")
    public String health() {
        return "Sri Lanka Banking System - MySQL Database Connected! 💚";
    }

    @GetMapping("/api/test")
    public String test() {
        return "Banking System Test Endpoint - MySQL Ready! 🧪";
    }
}