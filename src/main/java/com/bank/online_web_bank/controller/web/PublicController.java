package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Public Pages Controller
 * Handles public-facing pages (no authentication required)
 */
@Controller
@RequestMapping("/")
public class PublicController {
    
    /**
     * About Us Page
     * GET /about
     */
    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("pageTitle", "About Us - Sri Lanka Banking");
        return "public/about";
    }
    
    /**
     * Banking Services Page
     * GET /services
     */
    @GetMapping("/services")
    public String services(Model model) {
        model.addAttribute("pageTitle", "Banking Services - Sri Lanka Banking");
        return "public/services";
    }
    
    /**
     * Contact Us Page
     * GET /contact
     */
    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("pageTitle", "Contact Us - Sri Lanka Banking");
        return "public/contact";
    }
    
    /**
     * Privacy Policy Page
     * GET /privacy
     */
    @GetMapping("/privacy")
    public String privacy(Model model) {
        model.addAttribute("pageTitle", "Privacy Policy - Sri Lanka Banking");
        return "public/privacy";
    }
    
    /**
     * Terms & Conditions Page
     * GET /terms
     */
    @GetMapping("/terms")
    public String terms(Model model) {
        model.addAttribute("pageTitle", "Terms & Conditions - Sri Lanka Banking");
        return "public/terms";
    }
    
    /**
     * Security Information Page
     * GET /security
     */
    @GetMapping("/security")
    public String security(Model model) {
        model.addAttribute("pageTitle", "Security Information - Sri Lanka Banking");
        return "public/security";
    }
    
    /**
     * Help & FAQ Page
     * GET /help
     */
    @GetMapping("/help")
    public String help(Model model) {
        model.addAttribute("pageTitle", "Help & FAQ - Sri Lanka Banking");
        return "public/help";
    }
    
    /**
     * Branch Locator Page
     * GET /branches
     */
    @GetMapping("/branches")
    public String branches(Model model) {
        model.addAttribute("pageTitle", "Branch Locator - Sri Lanka Banking");
        return "public/branches";
    }
    
    /**
     * Interest Rates Page
     * GET /rates
     */
    @GetMapping("/rates")
    public String interestRates(Model model) {
        model.addAttribute("pageTitle", "Interest Rates - Sri Lanka Banking");
        return "public/rates";
    }
    
    /**
     * Loan Information Page
     * GET /loans
     */
    @GetMapping("/loans")
    public String loanInfo(Model model) {
        model.addAttribute("pageTitle", "Loan Information - Sri Lanka Banking");
        return "public/loans";
    }
}
