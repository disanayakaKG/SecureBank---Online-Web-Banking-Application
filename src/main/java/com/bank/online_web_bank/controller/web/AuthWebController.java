package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Authentication Web Controller
 * Handles login, registration, and authentication-related pages
 */
@Controller
@RequestMapping("/")
public class AuthWebController {
    
    /**
     * Home page - modern landing page
     * GET /
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pageTitle", "Sri Lanka Online Banking - Modern Banking Solutions");
        return "home/index"; // Returns templates/home/index.html
    }
    
    /**
     * Login page mapping
     * GET /login
     */
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "message", required = false) String message,
                       @RequestParam(value = "logout", required = false) String logout,
                       Model model) {
        
        model.addAttribute("pageTitle", "Sri Lanka Online Banking - Login");
        
        if (error != null) {
            model.addAttribute("error", "Invalid email or password");
        }
        if (message != null) {
            model.addAttribute("message", message);
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully");
        }
        
        return "auth/customer-login"; // Returns templates/auth/customer-login.html
    }
    
    /**
     * Alternative auth login route
     * GET /auth/login
     */
    @GetMapping("/auth/login")
    public String authLogin(@RequestParam(value = "error", required = false) String error,
                           @RequestParam(value = "message", required = false) String message,
                           @RequestParam(value = "logout", required = false) String logout,
                           Model model) {
        return login(error, message, logout, model);
    }
    
    /**
     * Customer login page
     * GET /auth/customer-login
     */
    @GetMapping("/auth/customer-login")
    public String customerLogin(@RequestParam(value = "error", required = false) String error,
                                @RequestParam(value = "message", required = false) String message,
                                @RequestParam(value = "logout", required = false) String logout,
                                Model model) {
        model.addAttribute("pageTitle", "Customer Login - Sri Lanka Banking");
        
        if (error != null) {
            model.addAttribute("error", "Invalid email or password");
        }
        if (message != null) {
            model.addAttribute("message", message);
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully");
        }
        
        return "auth/customer-login";
    }
    
    /**
     * OTP Verification page
     * GET /auth/verify-otp
     */
    @GetMapping("/auth/verify-otp")
    public String verifyOtp(Model model) {
        model.addAttribute("pageTitle", "Verify OTP - Sri Lanka Banking");
        return "auth/verify-otp";
    }
    
    /**
     * Registration page
     * GET /register
     */
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("pageTitle", "Create Account - Sri Lanka Banking");
        return "auth/register";
    }
    
    /**
     * Forgot password page
     * GET /forgot-password
     */
    @GetMapping("/forgot-password")
    public String forgotPassword(Model model) {
        model.addAttribute("pageTitle", "Forgot Password - Sri Lanka Banking");
        return "auth/forgot-password";
    }
    
    /**
     * Password reset page
     * GET /reset-password
     */
    @GetMapping("/reset-password")
    public String resetPassword(@RequestParam(value = "token", required = false) String token, 
                               Model model) {
        model.addAttribute("pageTitle", "Reset Password - Sri Lanka Banking");
        model.addAttribute("token", token);
        return "auth/reset-password";
    }
    
    /**
     * Staff Login page mapping
     * GET /staff/login
     */
    @GetMapping("/staff/login")
    public String staffLogin(@RequestParam(value = "error", required = false) String error,
                           @RequestParam(value = "message", required = false) String message,
                           @RequestParam(value = "logout", required = false) String logout,
                           Model model) {
        
        model.addAttribute("pageTitle", "Staff Portal - Sri Lanka Banking");
        
        if (error != null) {
            model.addAttribute("error", "Invalid staff credentials");
        }
        if (message != null) {
            model.addAttribute("message", message);
        }
        if (logout != null) {
            model.addAttribute("message", "Staff logout successful");
        }
        
        return "auth/staff-login";
    }
    


    /**
     * Role-based dashboard routing helper
     * This can be used by the authentication success handler
     */
    public static String getDashboardUrlForRole(String role) {
        switch (role) {
            case "CUSTOMER":
                return "/customer/dashboard";
            case "CASHIER":
                return "/staff/cashier/dashboard";
            case "LOAN_MANAGER":
                return "/staff/loan-manager/dashboard";
            case "BANK_MANAGER":
                return "/staff/bank-manager/dashboard";
            case "CUSTOMER_SUPPORT":
                return "/staff/support/dashboard";
            case "IT_PERSONNEL":
                return "/staff/it/dashboard";
            default:
                return "/staff/login";
        }
    }
}
