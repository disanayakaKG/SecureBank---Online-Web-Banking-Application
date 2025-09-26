package com.bank.online_web_bank.controller;

import com.bank.online_web_bank.dto.request.LoginRequest;
import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.request.ChangePasswordRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.LoginResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.service.AuthService;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.entity.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

/**
 * AuthController - University Level Authentication Controller
 * Handles authentication, registration, and session management
 * Industrial Grade Implementation for Banking System
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserService userService;
    
    // ========== PUBLIC AUTHENTICATION ENDPOINTS ==========
    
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
            
            // Set session attributes
            session.setAttribute("userId", loginResponse.getUserId());
            session.setAttribute("userRole", loginResponse.getRole());
            session.setAttribute("sessionId", loginResponse.getSessionId());
            
            log.info("Login successful for user: {} with role: {}", 
                loginResponse.getEmail(), loginResponse.getRole());
            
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
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ApiResponse.<LoginResponse>builder()
                    .success(false)
                    .message("Login failed")
                    .errorDetails(e.getMessage())
                    .errorCode("AUTH_FAILED")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * User Logout - Authenticated endpoint
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            String sessionId = (String) session.getAttribute("sessionId");
            Long userId = (Long) session.getAttribute("userId");
            
            if (sessionId != null && userId != null) {
                authService.logout(sessionId, userId);
                log.info("User {} logged out successfully", userId);
            }
            
            // Invalidate HTTP session
            session.invalidate();
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("Logout successful")
                    .data("User logged out successfully")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Logout failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Logout failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== PASSWORD MANAGEMENT ==========
    
    /**
     * Request Password Reset - Public endpoint
     * POST /api/auth/forgot-password
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @RequestParam("email") String email,
            HttpServletRequest httpRequest) {
        try {
            log.info("Password reset requested for email: {}", email);
            
            String resetToken = authService.generatePasswordResetToken(email);
            
            if (resetToken != null) {
                // In production, send email with reset link
                log.info("Password reset token generated for: {}", email);
                
                return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                        .success(true)
                        .message("Password reset instructions sent to your email")
                        .data("Reset token generated successfully")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            } else {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Invalid email address")
                        .errorDetails("No account found with this email")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
        } catch (Exception e) {
            log.error("Password reset request failed for email {}: {}", email, e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Password reset request failed")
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
            log.info("Password reset attempt with token: {}", token.substring(0, 8) + "...");
            
            boolean success = authService.resetPassword(token, newPassword);
            
            if (success) {
                return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                        .success(true)
                        .message("Password reset successfully")
                        .data("Your password has been updated")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            } else {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Password reset failed")
                        .errorDetails("Invalid or expired token")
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
                        .message("Authentication required")
                        .errorCode("AUTH_REQUIRED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            log.info("Password change attempt for user: {}", userId);
            
            boolean success = authService.changePassword(userId, 
                request.getCurrentPassword(), request.getNewPassword());
            
            if (success) {
                return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                        .success(true)
                        .message("Password changed successfully")
                        .data("Your password has been updated")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            } else {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Password change failed")
                        .errorDetails("Current password is incorrect")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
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
    
    // ========== SESSION MANAGEMENT ==========
    
    /**
     * Check Session Status - Authenticated endpoint
     * GET /api/auth/session/status
     */
    @GetMapping("/session/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSessionStatus(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            String sessionId = (String) session.getAttribute("sessionId");
            Long userId = (Long) session.getAttribute("userId");
            
            Map<String, Object> sessionInfo = new HashMap<>();
            
            if (sessionId != null && authService.validateSession(sessionId)) {
                User user = authService.getUserFromSession(sessionId);
                sessionInfo.put("isValid", true);
                sessionInfo.put("userId", userId);
                sessionInfo.put("userRole", user.getRole());
                sessionInfo.put("sessionId", sessionId);
                sessionInfo.put("createdAt", authService.getSessionCreationTime(sessionId));
                sessionInfo.put("expiresAt", authService.getSessionExpirationTime(sessionId));
                
            } else {
                sessionInfo.put("isValid", false);
                sessionInfo.put("message", "Session expired or invalid");
            }
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Session status retrieved")
                    .data(sessionInfo)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Session status check failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Session status check failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Refresh Session - Authenticated endpoint
     * POST /api/auth/session/refresh
     */
    @PostMapping("/session/refresh")
    public ResponseEntity<ApiResponse<String>> refreshSession(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            String sessionId = (String) session.getAttribute("sessionId");
            
            if (sessionId != null && authService.validateSession(sessionId)) {
                
                return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                        .success(true)
                        .message("Session refreshed successfully")
                        .data("Session extended")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Session refresh failed")
                        .errorDetails("Invalid or expired session")
                        .errorCode("SESSION_INVALID")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
        } catch (Exception e) {
            log.error("Session refresh failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Session refresh failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== ACCOUNT SECURITY ==========
    
    /**
     * Check Account Lock Status - Public endpoint
     * GET /api/auth/account-status
     */
    @GetMapping("/account-status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAccountStatus(
            @RequestParam("email") String email,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> accountStatus = new HashMap<>();
            
            boolean isLocked = authService.isAccountLocked(email);
            int remainingLockTime = authService.getRemainingLockoutTime(email);
            
            accountStatus.put("isLocked", isLocked);
            accountStatus.put("remainingLockTimeMinutes", remainingLockTime);
            
            if (isLocked) {
                accountStatus.put("message", "Account is locked due to multiple failed login attempts");
                accountStatus.put("unlockTime", "Account will unlock in " + remainingLockTime + " minutes");
            } else {
                accountStatus.put("message", "Account is accessible");
            }
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Account status retrieved")
                    .data(accountStatus)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Account status check failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Account status check failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== UTILITY METHODS ==========
    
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
    
    /**
     * Health check endpoint
     * GET /api/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Auth service is healthy")
                .data("Authentication service is running")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
}