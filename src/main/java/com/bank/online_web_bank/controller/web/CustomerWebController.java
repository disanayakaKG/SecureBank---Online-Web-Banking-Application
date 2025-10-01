package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Customer Web Controller
 * Handles all customer-facing web pages
 */
@Controller
@RequestMapping("/customer")
public class CustomerWebController {
    
    // ========== DASHBOARD ==========
    
    /**
     * Customer Dashboard
     * GET /customer/dashboard
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("pageTitle", "Dashboard - Sri Lanka Banking");
        return "customer/dashboard";
    }
    
    // ========== ACCOUNT MANAGEMENT ==========
    
    /**
     * View All Accounts
     * GET /customer/accounts
     */
    @GetMapping("/accounts")
    public String accounts(Model model) {
        model.addAttribute("pageTitle", "My Accounts - Sri Lanka Banking");
        return "customer/accounts";
    }
    
    /**
     * Account Details
     * GET /customer/accounts/{accountId}
     */
    @GetMapping("/accounts/{accountId}")
    public String accountDetails(@PathVariable Long accountId, Model model) {
        model.addAttribute("pageTitle", "Account Details - Sri Lanka Banking");
        model.addAttribute("accountId", accountId);
        return "customer/account-details";
    }
    
    // ========== TRANSACTION MANAGEMENT ==========
    
    /**
     * Transaction History
     * GET /customer/transactions
     */
    @GetMapping("/transactions")
    public String transactions(Model model) {
        model.addAttribute("pageTitle", "Transaction History - Sri Lanka Banking");
        return "customer/transactions";
    }
    
    /**
     * Money Transfer
     * GET /customer/transfer
     */
    @GetMapping("/transfer")
    public String transfer(Model model) {
        model.addAttribute("pageTitle", "Money Transfer - Sri Lanka Banking");
        return "customer/transfer";
    }
    
    // ========== BENEFICIARY MANAGEMENT ==========
    
    /**
     * Manage Beneficiaries
     * GET /customer/beneficiaries
     */
    @GetMapping("/beneficiaries")
    public String beneficiaries(Model model) {
        model.addAttribute("pageTitle", "Manage Beneficiaries - Sri Lanka Banking");
        return "customer/beneficiaries";
    }
    
    // ========== LOAN MANAGEMENT ==========
    
    /**
     * My Loans
     * GET /customer/loans
     */
    @GetMapping("/loans")
    public String loans(Model model) {
        model.addAttribute("pageTitle", "My Loans - Sri Lanka Banking");
        return "customer/loans";
    }
    
    /**
     * Loan Details
     * GET /customer/loans/{loanId}
     */
    @GetMapping("/loans/{loanId}")
    public String loanDetails(@PathVariable Long loanId, Model model) {
        model.addAttribute("pageTitle", "Loan Details - Sri Lanka Banking");
        model.addAttribute("loanId", loanId);
        return "customer/loan-details";
    }
    
    /**
     * Loan Application
     * GET /customer/loan-application
     */
    @GetMapping("/loan-application")
    public String loanApplication(Model model) {
        model.addAttribute("pageTitle", "Apply for Loan - Sri Lanka Banking");
        return "customer/loan-application";
    }
    
    // ========== KYC MANAGEMENT ==========
    
    /**
     * KYC Documents
     * GET /customer/kyc
     */
    @GetMapping("/kyc")
    public String kyc(Model model) {
        model.addAttribute("pageTitle", "KYC Documents - Sri Lanka Banking");
        return "customer/kyc";
    }
    
    // ========== SUPPORT ==========
    
    /**
     * Support Center
     * GET /customer/support
     */
    @GetMapping("/support")
    public String support(Model model) {
        model.addAttribute("pageTitle", "Support Center - Sri Lanka Banking");
        return "customer/support";
    }
    
    // ========== PROFILE MANAGEMENT ==========
    
    /**
     * User Profile
     * GET /customer/profile
     */
    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("pageTitle", "My Profile - Sri Lanka Banking");
        return "customer/profile";
    }
    
    /**
     * Account Settings
     * GET /customer/settings
     */
    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("pageTitle", "Account Settings - Sri Lanka Banking");
        return "customer/settings";
    }
    
    // ========== TRANSACTION MANAGEMENT ==========
    
    /**
     * Transfer Money Page
     * GET /customer/transfer-money
     */
    @GetMapping("/transfer-money")
    public String transferMoney(Model model) {
        model.addAttribute("pageTitle", "Transfer Money - Sri Lanka Banking");
        return "customer/transfer-money";
    }
    
    /**
     * Transaction History Page
     * GET /customer/transaction-history
     */
    @GetMapping("/transaction-history")
    public String transactionHistory(Model model) {
        model.addAttribute("pageTitle", "Transaction History - Sri Lanka Banking");
        return "customer/transaction-history";
    }
    
    /**
     * Customer Account Settings Page
     * GET /customer/account-settings
     */
    @GetMapping("/account-settings")
    public String accountSettings(Model model) {
        model.addAttribute("pageTitle", "Account Settings - Sri Lanka Banking");
        return "customer/account-settings";
    }
}
