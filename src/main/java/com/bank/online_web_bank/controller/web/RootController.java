package com.bank.online_web_bank.controller.web;

// NOTE: This controller is disabled to avoid conflicts with AuthWebController
// All root routing is handled by AuthWebController

//@Controller
public class RootController {
    
    // @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }
    
    // @GetMapping("/home")
    public String homePage() {
        return "redirect:/login";
    }
}
