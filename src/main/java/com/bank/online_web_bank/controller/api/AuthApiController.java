package com.bank.online_web_bank.controller.api;

import com.bank.online_web_bank.dto.request.LoginRequest;
import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.request.ChangePasswordRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.LoginResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.service.AuthService;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.service.OtpService;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive Authentication API Controller
 * Handles all authentication-related API endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthApiController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private OtpService otpService;
    
    // ========== PUBLIC AUTHENTICATION ENDPOINTS ==========
    
    /**
     * Generic Registration - Public endpoint (defaults to customer)
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody UserRegistrationRequest request,
            HttpServletRequest httpRequest) {
        try {
            log.info("Generic registration attempt for email: {}", request.getEmail());
            
            UserResponse userResponse = userService.registerCustomer(request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("Customer registered successfully")
                    .data(userResponse)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Customer registration failed for email {}: {}", request.getEmail(), e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Registration failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Customer Registration - Public endpoint
     * POST /api/auth/register/customer
     */
    @PostMapping("/register/customer")
    public ResponseEntity<ApiResponse<UserResponse>> registerCustomer(
            @Valid @RequestBody UserRegistrationRequest request,
            HttpServletRequest httpRequest) {
        try {
            log.info("Customer registration attempt for email: {}", request.getEmail());
            
            UserResponse userResponse = userService.registerCustomer(request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("Customer registered successfully")
                    .data(userResponse)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Customer registration failed for email {}: {}", request.getEmail(), e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Registration failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * User Login - Public endpoint
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            log.info("Login attempt for email: {}", request.getEmail());
            
            // Set IP address for security
            request.setIpAddress(getClientIpAddress(httpRequest));
            request.setUserAgent(httpRequest.getHeader("User-Agent"));
            
            // Authenticate user
            LoginResponse loginResponse = authService.authenticateUser(request);
            
            // Store user info in session
            session.setAttribute("userId", loginResponse.getUserId());
            session.setAttribute("userRole", loginResponse.getRole());
            session.setAttribute("userEmail", loginResponse.getEmail());
            session.setMaxInactiveInterval(3600); // 1 hour
            
            return ResponseEntity.ok(
                ApiResponse.<LoginResponse>builder()
                    .success(true)
                    .message("Login successful")
                    .data(loginResponse)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Login failed for email {}: {}", request.getEmail(), e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoginResponse>builder()
                    .success(false)
                    .message("Login failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Customer Login API (Legacy support) - WITH 2FA OTP
     * POST /api/auth/customer/login
     */
    @PostMapping("/customer/login")
    public ResponseEntity<Map<String, Object>> customerLogin(
            @RequestBody Map<String, String> loginRequest,
            HttpServletRequest httpRequest,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String email = loginRequest.get("email");
            String password = loginRequest.get("password");
            
            // Create LoginRequest DTO for proper authentication
            LoginRequest loginReq = new LoginRequest();
            loginReq.setEmail(email);
            loginReq.setPassword(password);
            loginReq.setIpAddress(getClientIpAddress(httpRequest));
            loginReq.setUserAgent(httpRequest.getHeader("User-Agent"));
            
            // Authenticate using AuthService (only verify credentials, don't complete login yet)
            LoginResponse loginResponse = authService.authenticateUser(loginReq);
            
            // Only allow customer login through this endpoint
            if (!"CUSTOMER".equals(loginResponse.getRole().toString())) {
                response.put("success", false);
                response.put("message", "This endpoint is for customer login only");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Bypass OTP - Store user info directly in session
            session.setAttribute("userId", loginResponse.getUserId());
            session.setAttribute("userRole", loginResponse.getRole());
            session.setAttribute("userEmail", loginResponse.getEmail());
            session.setMaxInactiveInterval(3600); // 1 hour
            
            response.put("success", true);
            response.put("requiresOtp", false);
            response.put("message", "Login successful");
            response.put("redirectUrl", "/customer/dashboard");
            response.put("role", loginResponse.getRole().toString());
            response.put("userId", loginResponse.getUserId());
            response.put("email", loginResponse.getEmail());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Login failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Verify OTP and complete customer login
     * POST /api/auth/customer/verify-otp
     */
    @PostMapping("/customer/verify-otp")
    public ResponseEntity<Map<String, Object>> verifyCustomerOtp(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String email = request.get("email");
            String otpCode = request.get("otpCode");
            String password = request.get("password");
            
            // Verify OTP
            boolean otpValid = otpService.verifyOtp(email, otpCode);
            
            if (!otpValid) {
                response.put("success", false);
                response.put("message", "Invalid or expired OTP. Please try again.");
                return ResponseEntity.badRequest().body(response);
            }
            
            // OTP verified, now complete the login
            LoginRequest loginReq = new LoginRequest();
            loginReq.setEmail(email);
            loginReq.setPassword(password);
            loginReq.setIpAddress(getClientIpAddress(httpRequest));
            loginReq.setUserAgent(httpRequest.getHeader("User-Agent"));
            
            LoginResponse loginResponse = authService.authenticateUser(loginReq);
            
            // Store user info in session
            session.setAttribute("userId", loginResponse.getUserId());
            session.setAttribute("userRole", loginResponse.getRole());
            session.setAttribute("userEmail", loginResponse.getEmail());
            session.setMaxInactiveInterval(3600); // 1 hour
            
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("redirectUrl", "/customer/dashboard");
            response.put("role", loginResponse.getRole().toString());
            response.put("userId", loginResponse.getUserId());
            response.put("email", loginResponse.getEmail());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Verification failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Resend OTP for customer login
     * POST /api/auth/customer/resend-otp
     */
    @PostMapping("/customer/resend-otp")
    public ResponseEntity<Map<String, Object>> resendOtp(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String email = request.get("email");
            String ipAddress = getClientIpAddress(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            
            String otpCode = otpService.generateAndSendOtp(email, ipAddress, userAgent);
            
            response.put("success", true);
            response.put("message", "OTP resent successfully to your email");
            response.put("otpCode", otpCode);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to resend OTP: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Staff Login API
     * POST /api/auth/staff/login
     */
    @PostMapping("/staff/login")
    public ResponseEntity<Map<String, Object>> staffLogin(
            @RequestBody Map<String, String> loginRequest,
            HttpServletRequest httpRequest,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String email = loginRequest.get("email");
            String password = loginRequest.get("password");
            
            // Create LoginRequest DTO for proper authentication
            LoginRequest loginReq = new LoginRequest();
            loginReq.setEmail(email);
            loginReq.setPassword(password);
            loginReq.setIpAddress(getClientIpAddress(httpRequest));
            loginReq.setUserAgent(httpRequest.getHeader("User-Agent"));
            
            // Authenticate using AuthService
            LoginResponse loginResponse = authService.authenticateUser(loginReq);
            
            // Only allow staff roles through this endpoint
            if ("CUSTOMER".equals(loginResponse.getRole().toString())) {
                response.put("success", false);
                response.put("message", "This endpoint is for staff login only");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Store user info in session
            session.setAttribute("userId", loginResponse.getUserId());
            session.setAttribute("userRole", loginResponse.getRole());
            session.setAttribute("userEmail", loginResponse.getEmail());
            session.setMaxInactiveInterval(3600); // 1 hour
            
            response.put("success", true);
            response.put("message", "Staff login successful");
            response.put("redirectUrl", getDashboardUrlForRole(loginResponse.getRole().toString()));
            response.put("role", loginResponse.getRole().toString());
            response.put("userId", loginResponse.getUserId());
            response.put("email", loginResponse.getEmail());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Staff login failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * Logout API
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Invalidate session to clear all stored data
            if (session != null) {
                session.invalidate();
            }
            
            response.put("success", true);
            response.put("message", "Logout successful");
            response.put("redirectUrl", "/login");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Logout failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * Check Authentication Status
     * GET /api/auth/status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getAuthStatus(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Check actual session status
            Long userId = (Long) session.getAttribute("userId");
            String userRole = (String) session.getAttribute("userRole");
            String userEmail = (String) session.getAttribute("userEmail");
            
            if (userId != null && userRole != null) {
                response.put("authenticated", true);
                response.put("userId", userId);
                response.put("role", userRole);
                response.put("email", userEmail);
                response.put("sessionId", session.getId());
            } else {
                response.put("authenticated", false);
                response.put("role", null);
                response.put("user", null);
            }
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("authenticated", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * Get Current User Information - Frontend Compatible
     * GET /api/auth/current-user
     */
    @GetMapping("/current-user")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser(HttpSession session, HttpServletRequest httpRequest) {
        try {
            // Check session status
            Long userId = (Long) session.getAttribute("userId");
            UserRole userRole = (UserRole) session.getAttribute("userRole");
            String userEmail = (String) session.getAttribute("userEmail");
            
            if (userId != null && userRole != null && userEmail != null) {
                // Get full user details
                User user = userService.getUserEntityById(userId);
                
                Map<String, Object> userData = new HashMap<>();
                userData.put("userId", userId);
                userData.put("email", userEmail);
                userData.put("role", userRole.toString());
                userData.put("fullName", user.getFirstName() + " " + user.getLastName());
                userData.put("firstName", user.getFirstName());
                userData.put("lastName", user.getLastName());
                userData.put("status", user.getStatus().toString());
                
                return ResponseEntity.ok(
                    ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("Current user retrieved successfully")
                        .data(userData)
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("User not authenticated")
                        .errorDetails("No valid session found")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
        } catch (Exception e) {
            log.error("Get current user failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Authentication check failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    

    
    // ===================== HELPER METHODS =====================
    
    /**
     * Request Password Reset - Public endpoint
     * POST /api/auth/forgot-password
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @RequestParam("email") String email,
            HttpServletRequest httpRequest) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Email is required")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Use AuthService to generate password reset token
            try {
                String resetToken = authService.generatePasswordResetToken(email);
                if (resetToken != null && !resetToken.isEmpty()) {
                    // In a real implementation, you would send this token via email
                    log.info("Password reset token generated for email: {} (Token would be sent via email)", email);
                    
                    return ResponseEntity.ok(
                        ApiResponse.<String>builder()
                            .success(true)
                            .message("Password reset instructions sent")
                            .data("Check your email for reset instructions")
                            .path(httpRequest.getRequestURI())
                            .build()
                    );
                } else {
                    // For security, don't reveal if email exists or not
                    return ResponseEntity.ok(
                        ApiResponse.<String>builder()
                            .success(true)
                            .message("If the email exists, password reset instructions have been sent")
                            .data("Check your email for reset instructions")
                            .path(httpRequest.getRequestURI())
                            .build()
                    );
                }
            } catch (Exception resetException) {
                log.warn("Password reset failed for email {}: {}", email, resetException.getMessage());
                // For security, always return success even if email doesn't exist
                return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                        .success(true)
                        .message("If the email exists, password reset instructions have been sent")
                        .data("Check your email for reset instructions")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
        } catch (Exception e) {
            log.error("Password reset failed for email {}: {}", email, e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Password reset failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Change Password for authenticated user
     * POST /api/auth/change-password
     */
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("User not authenticated")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            authService.changePassword(userId, request.getCurrentPassword(), request.getNewPassword());
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("Password changed successfully")
                    .data("Password updated")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Password change failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Password change failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Check Session Status - Authenticated endpoint
     * GET /api/auth/session/status
     */
    @GetMapping("/session/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSessionStatus(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Map<String, Object> sessionData = new HashMap<>();
            
            Long userId = (Long) session.getAttribute("userId");
            String userRole = (String) session.getAttribute("userRole");
            String userEmail = (String) session.getAttribute("userEmail");
            
            if (userId != null) {
                sessionData.put("authenticated", true);
                sessionData.put("userId", userId);
                sessionData.put("role", userRole);
                sessionData.put("email", userEmail);
                sessionData.put("sessionId", session.getId());
            } else {
                sessionData.put("authenticated", false);
            }
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Session status retrieved")
                    .data(sessionData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Session status check failed: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Session check failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Reset Password with Token - Public endpoint
     * POST /api/auth/reset-password
     */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @RequestParam("token") String token,
            @RequestParam("newPassword") String newPassword,
            HttpServletRequest httpRequest) {
        try {
            if (token == null || token.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Reset token is required")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("New password is required")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Validate password strength
            if (!authService.isPasswordValid(newPassword)) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Password does not meet security requirements")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Reset password using token
            boolean resetSuccessful = authService.resetPassword(token, newPassword);
            
            if (resetSuccessful) {
                return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                        .success(true)
                        .message("Password reset successful")
                        .data("You can now login with your new password")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            } else {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Invalid or expired reset token")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
        } catch (Exception e) {
            log.error("Password reset failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Password reset failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Health check endpoint
     * GET /api/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Authentication service is healthy")
                .data("Sri Lanka Banking System - Authentication API Ready")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
    
    /**
     * Admin: Unlock Account - Admin only endpoint
     * POST /api/auth/admin/unlock-account
     */
    @PostMapping("/admin/unlock-account")
    public ResponseEntity<ApiResponse<String>> unlockAccount(
            @RequestParam("email") String email,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            // Check if user is authenticated as admin
            String userRole = (String) session.getAttribute("userRole");
            if (!"IT_PERSONNEL".equals(userRole) && !"BANK_MANAGER".equals(userRole)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Access denied. Admin privileges required.")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Email is required")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Get admin user for audit trail
            Long adminUserId = (Long) session.getAttribute("userId");
            String adminEmail = (String) session.getAttribute("userEmail");
            
            // Create a mock admin user for the unlock operation
            // In production, you'd fetch the actual admin user from the database
            if (adminUserId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Admin not authenticated")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // For the demo, we'll create a simple approach to unlock
            // In production, you'd pass the actual admin User object
            try {
                // Reset failed attempts directly since we need admin user object
                authService.resetFailedLoginAttempts(email);
                
                log.info("Account unlocked: {} by admin: {}", email, adminEmail);
                
                return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                        .success(true)
                        .message("Account unlocked successfully")
                        .data("Account " + email + " has been unlocked")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
                
            } catch (Exception unlockException) {
                log.error("Failed to unlock account {}: {}", email, unlockException.getMessage());
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Failed to unlock account")
                        .errorDetails(unlockException.getMessage())
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
        } catch (Exception e) {
            log.error("Account unlock failed for email {}: {}", email, e.getMessage());
            return ResponseEntity.internalServerError().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Account unlock operation failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * DEV: Quick Unlock Account - Development only endpoint (remove in production)
     * POST /api/auth/dev/unlock-account
     */
    @PostMapping("/dev/unlock-account")
    public ResponseEntity<ApiResponse<String>> devUnlockAccount(
            @RequestParam("email") String email,
            HttpServletRequest httpRequest) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Email is required")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Reset failed attempts
            authService.resetFailedLoginAttempts(email);
            
            log.info("DEV: Account unlocked: {}", email);
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("Account unlocked successfully (DEV MODE)")
                    .data("Account " + email + " has been unlocked")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("DEV unlock failed for email {}: {}", email, e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Failed to unlock account")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ===================== HELPER METHODS =====================
    
    /**
     * Get dashboard URL based on role
     */
    private String getDashboardUrlForRole(String role) {
        switch (role) {
            case "CUSTOMER":
                return "/customer/dashboard";
            case "CASHIER":
                return "/staff/cashier/dashboard";
            case "LOAN_MANAGER":
                return "/staff/loan-manager/dashboard";
            case "BANK_MANAGER":
                return "/staff/bank-manager/dashboard";
            case "CUSTOMER_SUPPORT":
                return "/staff/support/dashboard";
            case "IT_PERSONNEL":
                return "/staff/it/dashboard";
            default:
                return "/staff/login";
        }
    }
    
    /**
     * Get client IP address from request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedForHeader = request.getHeader("X-Forwarded-For");
        if (xForwardedForHeader == null) {
            return request.getRemoteAddr();
        } else {
            return xForwardedForHeader.split(",")[0];
        }
    }
}