package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Staff Web Controller
 * Handles all staff-facing web pages for different roles
 */
@Controller
public class StaffWebController {
    
    // ========== CASHIER PAGES ==========
    
    /**
     * Cashier Dashboard
     * GET /cashier/dashboard
     */
    @GetMapping("/cashier/dashboard")
    public String cashierDashboard(Model model) {
        model.addAttribute("pageTitle", "Cashier Dashboard - Sri Lanka Banking");
        return "staff/cashier/dashboard";
    }
    
    /**
     * Customer Search
     * GET /cashier/customers
     */
    @GetMapping("/cashier/customers")
    public String customerSearch(Model model) {
        model.addAttribute("pageTitle", "Customer Search - Sri Lanka Banking");
        return "staff/cashier/customer-search";
    }
    
    /**
     * Customer Details
     * GET /cashier/customers/{customerId}
     */
    @GetMapping("/cashier/customers/{customerId}")
    public String customerDetails(@PathVariable Long customerId, Model model) {
        model.addAttribute("pageTitle", "Customer Details - Sri Lanka Banking");
        model.addAttribute("customerId", customerId);
        return "staff/cashier/customer-details";
    }
    
    /**
     * Process Transaction
     * GET /cashier/transactions
     */
    @GetMapping("/cashier/transactions")
    public String processTransaction(Model model) {
        model.addAttribute("pageTitle", "Process Transaction - Sri Lanka Banking");
        return "staff/cashier/process-transaction";
    }
    
    /**
     * Account Management
     * GET /cashier/accounts
     */
    @GetMapping("/cashier/accounts")
    public String accountManagement(Model model) {
        model.addAttribute("pageTitle", "Account Management - Sri Lanka Banking");
        return "staff/cashier/account-management";
    }
    
    /**
     * High-Value Transaction Approvals
     * GET /cashier/high-value-transactions
     */
    @GetMapping("/cashier/high-value-transactions")
    public String highValueTransactions(Model model) {
        model.addAttribute("pageTitle", "High-Value Transaction Approvals - Sri Lanka Banking");
        return "staff/cashier/high-value-transactions";
    }
    
    /**
     * Cash Deposit Page
     * GET /cashier/deposit
     */
    @GetMapping("/cashier/deposit")
    public String cashDeposit(Model model) {
        model.addAttribute("pageTitle", "Cash Deposit - Sri Lanka Banking");
        return "staff/cashier/deposit";
    }
    
    /**
     * Cash Withdrawal Page
     * GET /cashier/withdraw
     */
    @GetMapping("/cashier/withdraw")
    public String cashWithdraw(Model model) {
        model.addAttribute("pageTitle", "Cash Withdrawal - Sri Lanka Banking");
        return "staff/cashier/withdraw";
    }
    
    /**
     * Account Transfer Page
     * GET /cashier/transfer
     */
    @GetMapping("/cashier/transfer")
    public String accountTransfer(Model model) {
        model.addAttribute("pageTitle", "Account Transfer - Sri Lanka Banking");
        return "staff/cashier/transfer";
    }
    
    // ========== LOAN OFFICER PAGES ==========
    
    /**
     * Loan Officer Dashboard
     * GET /loan-officer/dashboard
     */
    @GetMapping("/loan-officer/dashboard")
    public String loanOfficerDashboard(Model model) {
        model.addAttribute("pageTitle", "Loan Officer Dashboard - Sri Lanka Banking");
        return "staff/loan-officer/dashboard";
    }
    
    /**
     * Loan Applications
     * GET /loan-officer/applications
     */
    @GetMapping("/loan-officer/applications")
    public String loanApplications(Model model) {
        model.addAttribute("pageTitle", "Loan Applications - Sri Lanka Banking");
        return "staff/loan-officer/applications";
    }
    
    /**
     * Loan Application Details
     * GET /loan-officer/applications/{loanId}
     */
    @GetMapping("/loan-officer/applications/{loanId}")
    public String loanApplicationDetails(@PathVariable Long loanId, Model model) {
        model.addAttribute("pageTitle", "Loan Application Details - Sri Lanka Banking");
        model.addAttribute("loanId", loanId);
        return "staff/loan-officer/application-details";
    }
    
    /**
     * Loan Portfolio
     * GET /loan-officer/portfolio
     */
    @GetMapping("/loan-officer/portfolio")
    public String loanPortfolio(Model model) {
        model.addAttribute("pageTitle", "Loan Portfolio - Sri Lanka Banking");
        return "staff/loan-officer/portfolio";
    }
    
    /**
     * Loan Products Management
     * GET /loan-officer/products
     */
    @GetMapping("/loan-officer/products")
    public String loanProducts(Model model) {
        model.addAttribute("pageTitle", "Loan Products - Sri Lanka Banking");
        return "staff/loan-officer/products";
    }
    
    /**
     * Edit Loan Product (Loan Manager)
     * GET /loan-manager/products/{productId}/edit
     */
    @GetMapping("/loan-manager/products/{productId}/edit")
    public String editLoanProduct(@PathVariable Long productId, Model model) {
        model.addAttribute("pageTitle", "Edit Loan Product - Sri Lanka Banking");
        model.addAttribute("productId", productId);
        return "staff/loan-manager/edit-product";
    }
    
    // ========== MANAGER PAGES ==========
    
    /**
     * Manager Dashboard
     * GET /manager/dashboard
     */
    @GetMapping("/manager/dashboard")
    public String managerDashboard(Model model) {
        model.addAttribute("pageTitle", "Manager Dashboard - Sri Lanka Banking");
        return "staff/manager/dashboard";
    }
    
    /**
     * Staff Management
     * GET /manager/staff
     */
    @GetMapping("/manager/staff")
    public String staffManagement(Model model) {
        model.addAttribute("pageTitle", "Staff Management - Sri Lanka Banking");
        return "staff/manager/staff-management";
    }
    
    /**
     * Financial Reports
     * GET /manager/reports
     */
    @GetMapping("/manager/reports")
    public String reports(Model model) {
        model.addAttribute("pageTitle", "Financial Reports - Sri Lanka Banking");
        return "staff/manager/reports";
    }
    
    /**
     * Risk Management
     * GET /manager/risk
     */
    @GetMapping("/manager/risk")
    public String riskManagement(Model model) {
        model.addAttribute("pageTitle", "Risk Management - Sri Lanka Banking");
        return "staff/manager/risk-management";
    }
    
    /**
     * Business Analytics
     * GET /manager/analytics
     */
    @GetMapping("/manager/analytics")
    public String analytics(Model model) {
        model.addAttribute("pageTitle", "Business Analytics - Sri Lanka Banking");
        return "staff/manager/analytics";
    }
    
    // ========== BANK MANAGER PAGES ==========
    
    /**
     * Bank Manager Dashboard
     * GET /bank-manager/dashboard
     */
    @GetMapping("/bank-manager/dashboard")
    public String bankManagerDashboard(Model model) {
        model.addAttribute("pageTitle", "Executive Dashboard - Sri Lanka Banking");
        return "staff/bank-manager/dashboard";
    }
    
    /**
     * Bank Manager Limit Approvals
     * GET /bank-manager/limit-approvals
     */
    @GetMapping("/bank-manager/limit-approvals")
    public String bankManagerLimitApprovals(Model model) {
        model.addAttribute("pageTitle", "Customer Limit Approvals - Sri Lanka Banking");
        return "staff/bank-manager/limit-approvals";
    }
    
    /**
     * Bank Manager KYC Document Approvals
     * GET /bank-manager/kyc-approvals
     */
    @GetMapping("/bank-manager/kyc-approvals")
    public String bankManagerKYCApprovals(Model model) {
        model.addAttribute("pageTitle", "KYC Document Approvals - Sri Lanka Banking");
        return "staff/bank-manager/kyc-approvals";
    }
    
    /**
     * Bank Manager Overview
     * GET /bank-manager/overview
     */
    @GetMapping("/bank-manager/overview")
    public String bankManagerOverview(Model model) {
        model.addAttribute("pageTitle", "Bank Overview - Sri Lanka Banking");
        return "staff/bank-manager/overview";
    }
    
    /**
     * Bank Manager Reports
     * GET /bank-manager/reports
     */
    @GetMapping("/bank-manager/reports")
    public String bankManagerReports(Model model) {
        model.addAttribute("pageTitle", "Analytics & Reports - Sri Lanka Banking");
        return "staff/bank-manager/reports";
    }
    
    /**
     * Bank Manager Staff Management
     * GET /bank-manager/staff
     */
    @GetMapping("/bank-manager/staff")
    public String bankManagerStaff(Model model) {
        model.addAttribute("pageTitle", "Staff Management - Sri Lanka Banking");
        return "staff/bank-manager/staff";
    }
    
    // ========== SUPPORT PAGES ==========
    
    /**
     * Support Dashboard
     * GET /support/dashboard
     */
    @GetMapping("/support/dashboard")
    public String supportDashboard(Model model) {
        model.addAttribute("pageTitle", "Support Dashboard - Sri Lanka Banking");
        return "staff/support/dashboard";
    }
    
    /**
     * Support Tickets Queue
     * GET /support/tickets
     */
    @GetMapping("/support/tickets")
    public String ticketQueue(Model model) {
        model.addAttribute("pageTitle", "Support Tickets - Sri Lanka Banking");
        return "staff/support/tickets";
    }
    
    /**
     * Support Ticket Details
     * GET /support/tickets/{ticketId}
     */
    @GetMapping("/support/tickets/{ticketId}")
    public String ticketDetails(@PathVariable Long ticketId, Model model) {
        model.addAttribute("pageTitle", "Ticket Details - Sri Lanka Banking");
        model.addAttribute("ticketId", ticketId);
        return "staff/support/ticket-details";
    }
    
    /**
     * Customer Assistance
     * GET /support/assistance
     */
    @GetMapping("/support/assistance")
    public String customerAssistance(Model model) {
        model.addAttribute("pageTitle", "Customer Assistance - Sri Lanka Banking");
        return "staff/support/assistance";
    }
    
    // ========== ADMIN PAGES ==========
    
    /**
     * Admin Dashboard
     * GET /admin/dashboard
     */
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("pageTitle", "Admin Dashboard - Sri Lanka Banking");
        return "staff/admin/dashboard";
    }
    
    /**
     * User Management
     * GET /admin/users
     */
    @GetMapping("/admin/users")
    public String userManagement(Model model) {
        model.addAttribute("pageTitle", "User Management - Sri Lanka Banking");
        return "staff/admin/user-management";
    }
    
    /**
     * System Configuration
     * GET /admin/system
     */
    @GetMapping("/admin/system")
    public String systemConfiguration(Model model) {
        model.addAttribute("pageTitle", "System Configuration - Sri Lanka Banking");
        return "staff/admin/system-config";
    }
    
    /**
     * Audit Logs
     * GET /admin/audit
     */
    @GetMapping("/admin/audit")
    public String auditLogs(Model model) {
        model.addAttribute("pageTitle", "Audit Logs - Sri Lanka Banking");
        return "staff/admin/audit-logs";
    }
    
    /**
     * System Reports
     * GET /admin/reports
     */
    @GetMapping("/admin/reports")
    public String systemReports(Model model) {
        model.addAttribute("pageTitle", "System Reports - Sri Lanka Banking");
        return "staff/admin/reports";
    }
    
    /**
     * Security Management
     * GET /admin/security
     */
    @GetMapping("/admin/security")
    public String securityManagement(Model model) {
        model.addAttribute("pageTitle", "Security Management - Sri Lanka Banking");
        return "staff/admin/security";
    }
    
    // ========== IT ADMIN PAGES ==========
    
    /**
     * IT Admin Dashboard
     * GET /staff/it/dashboard
     */
    @GetMapping("/staff/it/dashboard")
    public String itAdminDashboard(Model model) {
        model.addAttribute("pageTitle", "IT Admin Dashboard - Sri Lanka Banking");
        return "staff/it/dashboard";
    }
    
    /**
     * IT User Management
     * GET /staff/it/users
     */
    @GetMapping("/staff/it/users")
    public String itUserManagement(Model model) {
        model.addAttribute("pageTitle", "User Management - Sri Lanka Banking");
        return "staff/it/users";
    }
    
    /**
     * IT Create Staff
     * GET /staff/it/create-staff
     */
    @GetMapping("/staff/it/create-staff")
    public String itCreateStaff(Model model) {
        model.addAttribute("pageTitle", "Create Staff - Sri Lanka Banking");
        return "staff/it/create-staff";
    }
    
    /**
     * IT System Monitor
     * GET /staff/it/system
     */
    @GetMapping("/staff/it/system")
    public String itSystemMonitor(Model model) {
        model.addAttribute("pageTitle", "System Monitor - Sri Lanka Banking");
        return "staff/it/system";
    }
    
    /**
     * IT System Logs
     * GET /staff/it/logs
     */
    @GetMapping("/staff/it/logs")
    public String itSystemLogs(Model model) {
        model.addAttribute("pageTitle", "System Logs - Sri Lanka Banking");
        return "staff/it/logs";
    }
    
    /**
     * IT Limit Requests
     * GET /staff/it/limit-requests
     */
    @GetMapping("/staff/it/limit-requests")
    public String itLimitRequests(Model model) {
        model.addAttribute("pageTitle", "Transaction Limit Requests - Sri Lanka Banking");
        return "staff/it/limit-requests";
    }
    
    /**
     * IT Account Requests
     * GET /staff/it/account-requests
     */
    @GetMapping("/staff/it/account-requests")
    public String itAccountRequests(Model model) {
        model.addAttribute("pageTitle", "Account Opening Requests - Sri Lanka Banking");
        return "staff/it/account-requests";
    }
}
