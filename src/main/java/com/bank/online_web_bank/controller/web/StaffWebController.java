package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@Controller
public class StaffWebController {
    
    // ========== CASHIER PAGES ==========
    
    @GetMapping("/cashier/dashboard")
    public String cashierDashboard(Model model) {
        model.addAttribute("pageTitle", "Cashier Dashboard");
        return "staff/cashier/dashboard";
    }
    
    @GetMapping("/cashier/customers")
    public String customerSearch(Model model) {
        model.addAttribute("pageTitle", "Customer Search");
        return "staff/cashier/customer-search";
    }
    
    @GetMapping("/cashier/customers/{customerId}")
    public String customerDetails(@PathVariable Long customerId, Model model) {
        model.addAttribute("pageTitle", "Customer Details");
        model.addAttribute("customerId", customerId);
        return "staff/cashier/customer-details";
    }
    
    @GetMapping("/cashier/transactions")
    public String processTransaction(Model model) {
        model.addAttribute("pageTitle", "Process Transaction");
        return "staff/cashier/process-transaction";
    }
    
    @GetMapping("/cashier/accounts")
    public String accountManagement(Model model) {
        model.addAttribute("pageTitle", "Account Management");
        return "staff/cashier/account-management";
    }
    
    // ========== LOAN OFFICER PAGES ==========
    
    @GetMapping("/loan-officer/dashboard")
    public String loanOfficerDashboard(Model model) {
        model.addAttribute("pageTitle", "Loan Officer Dashboard");
        return "staff/loan-officer/dashboard";
    }
    
    @GetMapping("/loan-officer/applications")
    public String loanApplications(Model model) {
        model.addAttribute("pageTitle", "Loan Applications");
        return "staff/loan-officer/applications";
    }
    
    @GetMapping("/loan-officer/applications/{loanId}")
    public String loanApplicationDetails(@PathVariable Long loanId, Model model) {
        model.addAttribute("pageTitle", "Loan Application Details");
        model.addAttribute("loanId", loanId);
        return "staff/loan-officer/application-details";
    }
    
    @GetMapping("/loan-officer/portfolio")
    public String loanPortfolio(Model model) {
        model.addAttribute("pageTitle", "Loan Portfolio");
        return "staff/loan-officer/portfolio";
    }
    
    @GetMapping("/loan-officer/products")
    public String loanProducts(Model model) {
        model.addAttribute("pageTitle", "Loan Products");
        return "staff/loan-officer/products";
    }
    
    // ========== MANAGER PAGES ==========
    
    @GetMapping("/manager/dashboard")
    public String managerDashboard(Model model) {
        model.addAttribute("pageTitle", "Manager Dashboard");
        return "staff/manager/dashboard";
    }
    
    @GetMapping("/manager/staff")
    public String staffManagement(Model model) {
        model.addAttribute("pageTitle", "Staff Management");
        return "staff/manager/staff-management";
    }
    
    @GetMapping("/manager/reports")
    public String reports(Model model) {
        model.addAttribute("pageTitle", "Financial Reports");
        return "staff/manager/reports";
    }
    
    @GetMapping("/manager/risk")
    public String riskManagement(Model model) {
        model.addAttribute("pageTitle", "Risk Management");
        return "staff/manager/risk-management";
    }
    
    // ========== SUPPORT PAGES ==========
    
    @GetMapping("/support/dashboard")
    public String supportDashboard(Model model) {
        model.addAttribute("pageTitle", "Support Dashboard");
        return "staff/support/dashboard";
    }
    
    @GetMapping("/support/tickets")
    public String ticketQueue(Model model) {
        model.addAttribute("pageTitle", "Support Tickets");
        return "staff/support/tickets";
    }
    
    @GetMapping("/support/tickets/{ticketId}")
    public String ticketDetails(@PathVariable Long ticketId, Model model) {
        model.addAttribute("pageTitle", "Ticket Details");
        model.addAttribute("ticketId", ticketId);
        return "staff/support/ticket-details";
    }
    
    // ========== ADMIN PAGES ==========
    
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("pageTitle", "Admin Dashboard");
        return "staff/admin/dashboard";
    }
    
    @GetMapping("/admin/users")
    public String userManagement(Model model) {
        model.addAttribute("pageTitle", "User Management");
        return "staff/admin/user-management";
    }
    
    @GetMapping("/admin/system")
    public String systemConfiguration(Model model) {
        model.addAttribute("pageTitle", "System Configuration");
        return "staff/admin/system-config";
    }
    
    @GetMapping("/admin/audit")
    public String auditLogs(Model model) {
        model.addAttribute("pageTitle", "Audit Logs");
        return "staff/admin/audit-logs";
    }
    
    @GetMapping("/admin/reports")
    public String systemReports(Model model) {
        model.addAttribute("pageTitle", "System Reports");
        return "staff/admin/reports";
    }
}
