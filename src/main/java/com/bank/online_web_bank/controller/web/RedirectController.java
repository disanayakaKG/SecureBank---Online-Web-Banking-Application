package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;
import com.bank.online_web_bank.enums.UserRole;

@Controller
public class RedirectController {
    
    /**
     * Smart redirect after login based on user role
     */
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session) {
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        if (userRole == null) {
            return "redirect:/login";
        }
        
        switch (userRole) {
            case CUSTOMER:
                return "redirect:/customer/dashboard";
            case CASHIER:
                return "redirect:/cashier/dashboard";
            case LOAN_MANAGER:
                return "redirect:/loan-officer/dashboard";
            case BANK_MANAGER:
                return "redirect:/manager/dashboard";
            case CUSTOMER_SUPPORT:
                return "redirect:/support/dashboard";
            case IT_PERSONNEL:
                return "redirect:/admin/dashboard";
            default:
                return "redirect:/customer/dashboard";
        }
    }
    
    /**
     * Redirect old URLs for backward compatibility
     */
    @GetMapping("/signin")
    public String signin() {
        return "redirect:/login";
    }
    
    @GetMapping("/signup")
    public String signup() {
        return "redirect:/register";
    }
    
    @GetMapping("/home")
    public String home() {
        return "redirect:/";
    }
    
    /**
     * Quick access URLs
     */
    @GetMapping("/my-accounts")
    public String myAccounts() {
        return "redirect:/customer/accounts";
    }
    
    @GetMapping("/transfer-money")
    public String transferMoney() {
        return "redirect:/customer/transfer";
    }
    
    @GetMapping("/apply-loan")
    public String applyLoan() {
        return "redirect:/customer/loan-application";
    }
    
    @GetMapping("/my-profile")
    public String myProfile() {
        return "redirect:/customer/profile";
    }
}
