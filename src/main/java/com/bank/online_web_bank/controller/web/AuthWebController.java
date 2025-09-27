package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/")
public class AuthWebController {
    
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "message", required = false) String message,
                       Model model) {
        try {
            model.addAttribute("pageTitle", "Login");
            if (error != null) {
                model.addAttribute("error", "Invalid email or password");
            }
            if (message != null) {
                model.addAttribute("message", message);
            }
            return "auth/login";
        } catch (Exception e) {
            // If JSP fails, return simple HTML response
            return "redirect:/static/simple-login.html";
        }
    }
    
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("pageTitle", "Create Account");
        return "auth/register";
    }
    
    @GetMapping("/forgot-password")
    public String forgotPassword(Model model) {
        model.addAttribute("pageTitle", "Forgot Password");
        return "auth/forgot-password";
    }
    
    @GetMapping("/reset-password")
    public String resetPassword(@RequestParam(value = "token", required = false) String token,
                               Model model) {
        model.addAttribute("pageTitle", "Reset Password");
        model.addAttribute("token", token);
        return "auth/reset-password";
    }
    
    @GetMapping("/email-verification")
    public String emailVerification(@RequestParam(value = "token", required = false) String token,
                                  Model model) {
        model.addAttribute("pageTitle", "Email Verification");
        model.addAttribute("token", token);
        return "auth/email-verification";
    }
}
