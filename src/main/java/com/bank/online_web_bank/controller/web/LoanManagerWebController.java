package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/staff/loan-manager")
public class LoanManagerWebController {
    
    // ========== LOAN APPLICATIONS ==========
    
    /**
     * Loan Applications Management
     * GET /staff/loan-manager/applications
     */
    @GetMapping("/applications")
    public String loanApplications(Model model) {
        model.addAttribute("pageTitle", "Loan Applications - Loan Manager");
        model.addAttribute("userRole", "LOAN_MANAGER");
        return "staff/loan-manager/applications";
    }
    
    /**
     * Loan Application Details
     * GET /staff/loan-manager/applications/{loanId}
     */
    @GetMapping("/applications/{loanId}")
    public String loanApplicationDetails(@PathVariable Long loanId, Model model) {
        model.addAttribute("pageTitle", "Loan Application Details - Loan Manager");
        model.addAttribute("userRole", "LOAN_MANAGER");
        model.addAttribute("loanId", loanId);
        return "staff/loan-manager/application-details";
    }
    
    // ========== LOAN PRODUCTS ==========
    
    /**
     * Loan Products Management
     * GET /staff/loan-manager/products
     */
    @GetMapping("/products")
    public String loanProducts(Model model) {
        model.addAttribute("pageTitle", "Loan Products - Loan Manager");
        model.addAttribute("userRole", "LOAN_MANAGER");
        return "staff/loan-manager/products";
    }
    
    /**
     * Create Loan Product
     * GET /staff/loan-manager/products/create
     */
    @GetMapping("/products/create")
    public String createLoanProduct(Model model) {
        model.addAttribute("pageTitle", "Create Loan Product - Loan Manager");
        model.addAttribute("userRole", "LOAN_MANAGER");
        return "staff/loan-manager/create-product";
    }
    
    /**
     * Edit Loan Product
     * GET /staff/loan-manager/products/{productId}/edit
     */
    @GetMapping("/products/{productId}/edit")
    public String editLoanProduct(@PathVariable Long productId, Model model) {
        model.addAttribute("pageTitle", "Edit Loan Product - Loan Manager");
        model.addAttribute("userRole", "LOAN_MANAGER");
        model.addAttribute("productId", productId);
        return "staff/loan-manager/edit-product";
    }
    
    // ========== ACTIVE LOANS ==========
    
    /**
     * Active Loans Management
     * GET /staff/loan-manager/active-loans
     */
    @GetMapping("/active-loans")
    public String activeLoans(Model model) {
        model.addAttribute("pageTitle", "Active Loans - Loan Manager");
        model.addAttribute("userRole", "LOAN_MANAGER");
        return "staff/loan-manager/active-loans";
    }
    
    /**
     * Loan Details
     * GET /staff/loan-manager/loans/{loanId}
     */
    @GetMapping("/loans/{loanId}")
    public String loanDetails(@PathVariable Long loanId, Model model) {
        model.addAttribute("pageTitle", "Loan Details - Loan Manager");
        model.addAttribute("userRole", "LOAN_MANAGER");
        model.addAttribute("loanId", loanId);
        return "staff/loan-manager/loan-details";
    }
    
    // ========== REPORTS ==========
    
    /**
     * Loan Reports
     * GET /staff/loan-manager/reports
     */
    @GetMapping("/reports")
    public String loanReports(Model model) {
        model.addAttribute("pageTitle", "Loan Reports - Loan Manager");
        model.addAttribute("userRole", "LOAN_MANAGER");
        return "staff/loan-manager/reports";
    }
}