package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Dashboard Controller
 * Handles all dashboard-related web pages for different user roles
 */
@Controller
@RequestMapping("/")
public class DashboardController {
    
    // ===================== STAFF DASHBOARDS =====================
    
    /**
     * Cashier Dashboard - Transaction Processing
     * GET /staff/cashier/dashboard
     */
    @GetMapping("/staff/cashier/dashboard")
    public String cashierDashboard(Model model) {
        model.addAttribute("pageTitle", "Cashier Portal - Staff Dashboard");
        model.addAttribute("userRole", "CASHIER");
        return "staff/cashier/dashboard";
    }
    
    /**
     * Loan Manager Dashboard - Loan Management
     * GET /staff/loan-manager/dashboard
     */
    @GetMapping("/staff/loan-manager/dashboard")
    public String loanManagerDashboard(Model model) {
        model.addAttribute("pageTitle", "Loan Manager - Staff Portal");
        model.addAttribute("userRole", "LOAN_MANAGER");
        return "staff/loan-manager/dashboard";
    }
    
    /**
     * Bank Manager Dashboard - Executive Overview
     * GET /staff/bank-manager/dashboard
     */
    @GetMapping("/staff/bank-manager/dashboard")
    public String bankManagerDashboard(Model model) {
        model.addAttribute("pageTitle", "Executive Dashboard - Bank Manager");
        model.addAttribute("userRole", "BANK_MANAGER");
        return "staff/bank-manager/dashboard";
    }
    
    /**
     * Customer Support Dashboard - Support Portal
     * GET /staff/support/dashboard
     */
    @GetMapping("/staff/support/dashboard")
    public String customerSupportDashboard(Model model) {
        model.addAttribute("pageTitle", "Customer Support - Staff Portal");
        model.addAttribute("userRole", "CUSTOMER_SUPPORT");
        return "staff/support/dashboard";
    }
    
    /**
     * IT Administrator Dashboard - System Administration
     * GET /staff/it/dashboard
     */
    @GetMapping("/staff/it/dashboard")
    public String itAdminDashboard(Model model) {
        model.addAttribute("pageTitle", "IT Administration - System Portal");
        model.addAttribute("userRole", "IT_PERSONNEL");
        return "staff/it/dashboard";
    }
    
    // ===================== STAFF MANAGEMENT PAGES =====================
    
    /**
     * Staff List Page (IT Admin only)
     * GET /staff/manage/list
     */
    @GetMapping("/staff/manage/list")
    public String staffList(Model model) {
        model.addAttribute("pageTitle", "Staff Management - IT Portal");
        return "staff/manage/list";
    }
    
    /**
     * Create Staff Page (IT Admin only)
     * GET /staff/manage/create
     */
    @GetMapping("/staff/manage/create")
    public String createStaff(Model model) {
        model.addAttribute("pageTitle", "Create Staff - IT Portal");
        return "staff/manage/create";
    }
    
    /**
     * System Settings Page (IT Admin only)
     * GET /staff/system/settings
     */
    @GetMapping("/staff/system/settings")
    public String systemSettings(Model model) {
        model.addAttribute("pageTitle", "System Settings - IT Portal");
        return "staff/system/settings";
    }
    
    // ===================== REPORTS AND ANALYTICS =====================
    
    /**
     * Reports Dashboard (Manager level access)
     * GET /reports/dashboard
     */
    @GetMapping("/reports/dashboard")
    public String reportsDashboard(Model model) {
        model.addAttribute("pageTitle", "Reports & Analytics - Management Portal");
        return "reports/dashboard";
    }
    
    /**
     * Financial Reports (Manager level access)
     * GET /reports/financial
     */
    @GetMapping("/reports/financial")
    public String financialReports(Model model) {
        model.addAttribute("pageTitle", "Financial Reports - Management Portal");
        return "reports/financial";
    }
    
    /**
     * Loan Reports (Loan Manager access)
     * GET /reports/loans
     */
    @GetMapping("/reports/loans")
    public String loanReports(Model model) {
        model.addAttribute("pageTitle", "Loan Reports - Management Portal");
        return "reports/loans";
    }
}