package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/customer")
public class CustomerWebController {
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("pageTitle", "Dashboard");
        return "customer/dashboard";
    }
    
    @GetMapping("/accounts")
    public String accounts(Model model) {
        model.addAttribute("pageTitle", "My Accounts");
        return "customer/accounts";
    }
    
    @GetMapping("/accounts/{accountId}")
    public String accountDetails(@PathVariable Long accountId, Model model) {
        model.addAttribute("pageTitle", "Account Details");
        model.addAttribute("accountId", accountId);
        return "customer/account-details";
    }
    
    @GetMapping("/transactions")
    public String transactions(Model model) {
        model.addAttribute("pageTitle", "Transaction History");
        return "customer/transactions";
    }
    
    @GetMapping("/transfer")
    public String transfer(Model model) {
        model.addAttribute("pageTitle", "Transfer Money");
        return "customer/transfer";
    }
    
    @GetMapping("/beneficiaries")
    public String beneficiaries(Model model) {
        model.addAttribute("pageTitle", "Manage Beneficiaries");
        return "customer/beneficiaries";
    }
    
    @GetMapping("/loans")
    public String loans(Model model) {
        model.addAttribute("pageTitle", "My Loans");
        return "customer/loans";
    }
    
    @GetMapping("/loans/{loanId}")
    public String loanDetails(@PathVariable Long loanId, Model model) {
        model.addAttribute("pageTitle", "Loan Details");
        model.addAttribute("loanId", loanId);
        return "customer/loan-details";
    }
    
    @GetMapping("/loan-application")
    public String loanApplication(Model model) {
        model.addAttribute("pageTitle", "Apply for Loan");
        return "customer/loan-application";
    }
    
    @GetMapping("/kyc")
    public String kyc(Model model) {
        model.addAttribute("pageTitle", "KYC Documents");
        return "customer/kyc";
    }
    
    @GetMapping("/support")
    public String support(Model model) {
        model.addAttribute("pageTitle", "Support Tickets");
        return "customer/support";
    }
    
    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("pageTitle", "My Profile");
        return "customer/profile";
    }
    
    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("pageTitle", "Account Settings");
        return "customer/settings";
    }
}
