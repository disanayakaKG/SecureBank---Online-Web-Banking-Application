package com.bank.online_web_bank.controller.web;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Error Web Controller
 * Handles application errors and provides user-friendly error pages
 */
@Controller
public class ErrorWebController implements ErrorController {
    
    /**
     * Global Error Handler
     * Handles all application errors and displays appropriate error pages
     */
    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        
        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());
            
            switch (statusCode) {
                case 404:
                    model.addAttribute("pageTitle", "Page Not Found - Sri Lanka Banking");
                    model.addAttribute("errorCode", "404");
                    model.addAttribute("errorMessage", "The page you are looking for could not be found.");
                    return "error/404";
                    
                case 403:
                    model.addAttribute("pageTitle", "Access Denied - Sri Lanka Banking");
                    model.addAttribute("errorCode", "403");
                    model.addAttribute("errorMessage", "You don't have permission to access this resource.");
                    return "error/403";
                    
                case 500:
                    model.addAttribute("pageTitle", "Server Error - Sri Lanka Banking");
                    model.addAttribute("errorCode", "500");
                    model.addAttribute("errorMessage", "An internal server error occurred. Please try again later.");
                    return "error/500";
                    
                default:
                    model.addAttribute("pageTitle", "Error - Sri Lanka Banking");
                    model.addAttribute("errorCode", statusCode);
                    model.addAttribute("errorMessage", "An unexpected error occurred.");
                    return "error/general";
            }
        }
        
        model.addAttribute("pageTitle", "Error - Sri Lanka Banking");
        model.addAttribute("errorCode", "Unknown");
        model.addAttribute("errorMessage", "An unexpected error occurred.");
        return "error/general";
    }
    
    /**
     * Unauthorized Access Handler
     * GET /unauthorized
     */
    @RequestMapping("/unauthorized")
    public String unauthorized(Model model) {
        model.addAttribute("pageTitle", "Unauthorized Access - Sri Lanka Banking");
        model.addAttribute("errorMessage", "Please log in to access this page.");
        return "error/unauthorized";
    }
    
    /**
     * Maintenance Mode Handler
     * GET /maintenance
     */
    @RequestMapping("/maintenance")
    public String maintenance(Model model) {
        model.addAttribute("pageTitle", "System Maintenance - Sri Lanka Banking");
        model.addAttribute("message", "The system is currently under maintenance. Please try again later.");
        return "error/maintenance";
    }
}
