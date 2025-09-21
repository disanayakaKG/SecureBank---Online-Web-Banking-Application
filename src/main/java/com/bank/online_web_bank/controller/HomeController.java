package com.bank.online_web_bank.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    
    @GetMapping("/")
    public String home() {
        return "🏦 Online Banking Application is running successfully! ✅";
    }
    
    @GetMapping("/health")
    public String health() {
        return "Application is healthy! 💚";
    }
    
    @GetMapping("/test")
    public String test() {
        return "Test endpoint working! 🧪";
    }
}