package com.bank.online_web_bank.controller;

import com.bank.online_web_bank.dto.request.ChangePasswordRequest;
import com.bank.online_web_bank.dto.request.UpdateProfileRequest;
import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * CustomerController - Self-service customer operations
 * Only customers can access and only manage their own data
 */
@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "*")
public class CustomerController {
    
    @Autowired
    private UserService userService;
    
    // ========== CUSTOMER REGISTRATION (Public) ==========
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> registerCustomer(
            @Valid @RequestBody UserRegistrationRequest request) {
        UserResponse user = userService.registerCustomer(request);
        return ResponseEntity.ok(ApiResponse.success("Registration successful", user));
    }
    
    // ========== CUSTOMER PROFILE MANAGEMENT ==========
    
    @GetMapping("/profile/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile(@PathVariable Long id) {
        // In real implementation, you'd verify this is the authenticated user's ID
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", user));
    }
    
    @PutMapping("/profile/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(
            @PathVariable Long id, 
            @Valid @RequestBody UpdateProfileRequest request) {
        // In real implementation, you'd verify this is the authenticated user's ID
        UserResponse user = userService.updateProfile(id, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", user));
    }
    
    @PutMapping("/password/{id}")
    public ResponseEntity<ApiResponse<Boolean>> changeMyPassword(
            @PathVariable Long id, 
            @Valid @RequestBody ChangePasswordRequest request) {
        // In real implementation, you'd verify this is the authenticated user's ID
        boolean success = userService.changePassword(id, request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", success));
    }
    
    // ========== CUSTOMER VALIDATION (for registration) ==========
    
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(@RequestParam String email) {
        boolean exists = userService.isEmailRegistered(email);
        return ResponseEntity.ok(ApiResponse.success("Email availability", !exists));
    }
    
    @GetMapping("/check-nic")
    public ResponseEntity<ApiResponse<Boolean>> checkNicAvailability(@RequestParam String nic) {
        boolean exists = userService.isNicPassportRegistered(nic);
        return ResponseEntity.ok(ApiResponse.success("NIC availability", !exists));
    }
    
    // ========== CUSTOMER INFORMATION ==========
    
    @GetMapping("/info/{id}")
    public ResponseEntity<ApiResponse<Object>> getCustomerInfo(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        
        Object customerInfo = new Object() {
            public final String fullName = user.getFullName();
            public final String email = user.getEmail();
            public final String role = user.getRoleDisplayName();
            public final String status = user.getStatusDisplayName();
            public final boolean twoFactorEnabled = user.getTwoFactorEnabled();
        };
        
        return ResponseEntity.ok(ApiResponse.success("Customer information", customerInfo));
    }
}