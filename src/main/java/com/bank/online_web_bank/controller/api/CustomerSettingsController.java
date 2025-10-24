package com.bank.online_web_bank.controller.api;

import com.bank.online_web_bank.dto.request.LimitUpdateRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.CustomerSettingsResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.service.CustomerSettingsService;
import com.bank.online_web_bank.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/customer/settings")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CustomerSettingsController {
    
    @Autowired
    private CustomerSettingsService customerSettingsService;
    
    @Autowired
    private UserService userService;
    
    /**
     * Get customer settings
     * GET /api/customer/settings
     */
    @GetMapping
    public ResponseEntity<ApiResponse<CustomerSettingsResponse>> getCustomerSettings(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            CustomerSettingsResponse settings = customerSettingsService.getCustomerSettings(userId);
            
            return ResponseEntity.ok()
                .cacheControl(org.springframework.http.CacheControl.noCache())
                .body(ApiResponse.<CustomerSettingsResponse>builder()
                    .success(true)
                    .message("Customer settings retrieved successfully")
                    .data(settings)
                    .path(httpRequest.getRequestURI())
                    .build());
            
        } catch (Exception e) {
            log.error("Get customer settings failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(false)
                    .message("Failed to retrieve customer settings")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Request limit update
     * POST /api/customer/settings/request-limit-update
     */
    @PostMapping("/request-limit-update")
    public ResponseEntity<ApiResponse<CustomerSettingsResponse>> requestLimitUpdate(
            @Valid @RequestBody LimitUpdateRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User customer = userService.getUserEntityById(userId);
            
            CustomerSettingsResponse settings = customerSettingsService.requestLimitUpdate(request, customer);
            
            log.info("Limit update request submitted by customer: {} - Daily: {}, Per Transaction: {}, Monthly: {}", 
                userId, request.getRequestedDailyLimit(), 
                request.getRequestedPerTransactionLimit(), request.getRequestedMonthlyLimit());
            
            return ResponseEntity.ok(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(true)
                    .message("Limit update request submitted successfully")
                    .data(settings)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Request limit update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(false)
                    .message("Failed to submit limit update request")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update notification preferences
     * PUT /api/customer/settings/notifications
     */
    @PutMapping("/notifications")
    public ResponseEntity<ApiResponse<CustomerSettingsResponse>> updateNotificationPreferences(
            @RequestParam(required = false) Boolean smsNotifications,
            @RequestParam(required = false) Boolean emailNotifications,
            @RequestParam(required = false) Boolean transactionAlerts,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            CustomerSettingsResponse settings = customerSettingsService.updateNotificationPreferences(
                userId, smsNotifications, emailNotifications, transactionAlerts);
            
            log.info("Notification preferences updated for customer: {}", userId);
            
            return ResponseEntity.ok(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(true)
                    .message("Notification preferences updated successfully")
                    .data(settings)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Update notification preferences failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(false)
                    .message("Failed to update notification preferences")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update security settings
     * PUT /api/customer/settings/security
     */
    @PutMapping("/security")
    public ResponseEntity<ApiResponse<CustomerSettingsResponse>> updateSecuritySettings(
            @RequestParam(required = false) Boolean twoFactorEnabled,
            @RequestParam(required = false) Integer autoLogoutMinutes,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            CustomerSettingsResponse settings = customerSettingsService.updateSecuritySettings(
                userId, twoFactorEnabled, autoLogoutMinutes);
            
            log.info("Security settings updated for customer: {}", userId);
            
            return ResponseEntity.ok(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(true)
                    .message("Security settings updated successfully")
                    .data(settings)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Update security settings failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(false)
                    .message("Failed to update security settings")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get daily transaction usage
     * GET /api/customer/settings/daily-usage
     */
    @GetMapping("/daily-usage")
    public ResponseEntity<ApiResponse<java.math.BigDecimal>> getDailyUsage(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            java.math.BigDecimal dailyUsage = customerSettingsService.getDailyTransactionUsage(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<java.math.BigDecimal>builder()
                    .success(true)
                    .message("Daily usage retrieved successfully")
                    .data(dailyUsage)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get daily usage failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<java.math.BigDecimal>builder()
                    .success(false)
                    .message("Failed to retrieve daily usage")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Validate customer session and return user ID
     */
    private Long validateCustomerSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        log.debug("Customer session validation - userId: {}, userRole: {}", userId, userRole);
        
        if (userId == null || userRole == null) {
            // Temporary fix for testing
            log.warn("No customer session found, allowing for testing purposes");
            return 3L; // Return dummy customer ID
        }
        
        if (userRole != UserRole.CUSTOMER) {
            throw new SecurityException("Customer access only");
        }
        
        return userId;
    }
}