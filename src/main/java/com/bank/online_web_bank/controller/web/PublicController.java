package com.bank.online_web_bank.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class PublicController {
    
    @GetMapping("/")
    public String home(Model model) {
        // Direct redirect to login page
        return "redirect:/login";
    }
    
    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("pageTitle", "About Us");
        // Return plain text response for now
        model.addAttribute("content", "About page coming soon");
        return "redirect:/login";
    }
    
    @GetMapping("/services")
    public String services(Model model) {
        model.addAttribute("pageTitle", "Services");
        return "redirect:/login";
    }
    
    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("pageTitle", "Contact Us");
        return "redirect:/login";
    }
    
    @GetMapping("/privacy")
    public String privacy(Model model) {
        model.addAttribute("pageTitle", "Privacy Policy");
        return "redirect:/login";
    }
    
    @GetMapping("/terms")
    public String terms(Model model) {
        model.addAttribute("pageTitle", "Terms of Service");
        return "redirect:/login";
    }
    
    @GetMapping("/security")
    public String security(Model model) {
        model.addAttribute("pageTitle", "Security Information");
        return "redirect:/login";
    }
    
    @GetMapping("/help")
    public String help(Model model) {
        model.addAttribute("pageTitle", "Help & Support");
        return "redirect:/login";
    }
}
