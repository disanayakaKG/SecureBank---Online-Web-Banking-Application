package com.bank.online_web_bank.controller;

import com.bank.online_web_bank.dto.request.CreateSystemConfigRequest;
import com.bank.online_web_bank.dto.request.UpdateSystemConfigRequest;
import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.SystemConfigResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.dto.response.AuditLogResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;
import com.bank.online_web_bank.enums.ConfigCategory;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.service.SystemConfigService;
import com.bank.online_web_bank.service.AuditLogService;
import com.bank.online_web_bank.service.ReportService;
import com.bank.online_web_bank.service.NotificationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * AdminController - University Level System Administration Controller
 * Handles IT Personnel operations for system management and configuration
 * Industrial Grade Implementation for Sri Lankan Banking System
 * 
 * Security: Only IT_PERSONNEL role can access these endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('IT_PERSONNEL')")
public class AdminController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private SystemConfigService systemConfigService;
    
    @Autowired
    private AuditLogService auditLogService;
    
    @Autowired
    private ReportService reportService;
    
    @Autowired
    private NotificationService notificationService;
    
    // ========== ADMIN DASHBOARD ==========
    
    /**
     * Get Admin Dashboard
     * GET /api/admin/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAdminDashboard(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateAdminSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            Map<String, Object> dashboardData = new HashMap<>();
            
            // System statistics
            dashboardData.put("totalUsers", userService.getTotalCustomers() + userService.getTotalStaff());
            dashboardData.put("totalCustomers", userService.getTotalCustomers());
            dashboardData.put("totalStaff", userService.getTotalStaff());
            dashboardData.put("activeUsers", userService.countUsersByStatus(UserStatus.ACTIVE));
            dashboardData.put("pendingUsers", userService.countUsersByStatus(UserStatus.PENDING));
            
            // System health metrics
            dashboardData.put("systemConfigurations", systemConfigService.getActiveConfigurations().size());
            dashboardData.put("maintenanceMode", systemConfigService.isMaintenanceMode());
            dashboardData.put("lastSystemUpdate", getLastSystemUpdate());
            
            // Recent activity
            dashboardData.put("recentAuditLogs", auditLogService.getRecentAuditLogs(10));
            dashboardData.put("systemAlerts", getSystemAlerts());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Admin dashboard retrieved successfully")
                    .data(dashboardData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get admin dashboard failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve admin dashboard")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== USER MANAGEMENT ==========
    
    /**
     * Get All Users
     * GET /api/admin/users
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) UserStatus status,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateAdminSession(session);
            
            List<UserResponse> users;
            
            if (role != null && status != null) {
                users = userService.findByRoleAndStatus(role, status);
            } else if (role != null) {
                users = userService.findUserByRole(role);
            } else if (status != null) {
                users = userService.findUserByStatus(status);
            } else {
                users = userService.getAllUsers();
            }
            
            return ResponseEntity.ok(
                ApiResponse.<List<UserResponse>>builder()
                    .success(true)
                    .message("Users retrieved successfully")
                    .data(users)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get all users failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<UserResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve users")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Create Staff User
     * POST /api/admin/users/staff
     */
    @PostMapping("/users/staff")
    public ResponseEntity<ApiResponse<UserResponse>> createStaffUser(
            @Valid @RequestBody UserRegistrationRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long adminUserId = validateAdminSession(session);
            User adminUser = userService.getUserEntityById(adminUserId);
            
            // Ensure it's a staff role
            if (request.getRole() == null || request.getRole() == UserRole.CUSTOMER) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<UserResponse>builder()
                        .success(false)
                        .message("Invalid role for staff creation")
                        .errorDetails("Staff role must be specified")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            log.info("Staff user creation by admin: {} with role: {}", adminUserId, request.getRole());
            
            UserResponse newStaffUser = userService.createStaffUser(request, adminUser);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("Staff user created successfully")
                    .data(newStaffUser)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Staff user creation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Staff user creation failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update User Status
     * PUT /api/admin/users/{userId}/status
     */
    @PutMapping("/users/{userId}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam UserStatus status,
            @RequestParam(required = false) String reason,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long adminUserId = validateAdminSession(session);
            User adminUser = userService.getUserEntityById(adminUserId);
            
            log.info("User status update by admin: {} for user: {} to status: {}", 
                adminUserId, userId, status);
            
            UserResponse updatedUser = userService.updateUserStatus(userId, status, adminUser);
            
            return ResponseEntity.ok(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("User status updated successfully")
                    .data(updatedUser)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("User status update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("User status update failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Reset User Password
     * POST /api/admin/users/{userId}/reset-password
     */
    @PostMapping("/users/{userId}/reset-password")
    public ResponseEntity<ApiResponse<String>> resetUserPassword(
            @PathVariable Long userId,
            @RequestParam(required = false) String newPassword,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long adminUserId = validateAdminSession(session);
            User adminUser = userService.getUserEntityById(adminUserId);
            
            log.info("Password reset by admin: {} for user: {}", adminUserId, userId);
            
            String resetResult = userService.resetUserPassword(userId, newPassword, adminUser);
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("Password reset successfully")
                    .data(resetResult)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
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
    
    // ========== SYSTEM CONFIGURATION ==========
    
    /**
     * Get System Configurations
     * GET /api/admin/system/config
     */
    @GetMapping("/system/config")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemConfigurations(
            @RequestParam(required = false) ConfigCategory category,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateAdminSession(session);
            
            Map<String, Object> configData = new HashMap<>();
            
            if (category != null) {
                configData.put("configurations", systemConfigService.getConfigurationsByCategory(category));
                configData.put("category", category.getDisplayName());
            } else {
                configData.put("configurations", systemConfigService.getAllConfigurations());
                configData.put("categories", systemConfigService.getAvailableCategories());
            }
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("System configurations retrieved successfully")
                    .data(configData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get system configurations failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve system configurations")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update System Configuration
     * PUT /api/admin/system/config/{configKey}
     */
    @PutMapping("/system/config/{configKey}")
    public ResponseEntity<ApiResponse<SystemConfigResponse>> updateSystemConfig(
            @PathVariable String configKey,
            @RequestParam String newValue,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long adminUserId = validateAdminSession(session);
            User adminUser = userService.getUserEntityById(adminUserId);
            
            log.info("System config update by admin: {} for key: {} to value: {}", 
                adminUserId, configKey, newValue);
            
            SystemConfigResponse updatedConfig = systemConfigService.updateConfigAndReturnResponse(configKey, newValue, adminUser);
            
            return ResponseEntity.ok(
                ApiResponse.<SystemConfigResponse>builder()
                    .success(true)
                    .message("System configuration updated successfully")
                    .data(updatedConfig)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("System config update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<SystemConfigResponse>builder()
                    .success(false)
                    .message("System configuration update failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Create System Configuration
     * POST /api/admin/system/config
     */
    @PostMapping("/system/config")
    public ResponseEntity<ApiResponse<SystemConfigResponse>> createSystemConfig(
            @Valid @RequestBody CreateSystemConfigRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long adminUserId = validateAdminSession(session);
            User adminUser = userService.getUserEntityById(adminUserId);
            
            log.info("System config creation by admin: {} for key: {}", adminUserId, request.getConfigKey());
            
            SystemConfigResponse newConfig = systemConfigService.createConfigAndReturnResponse(
                request.getConfigKey(),
                request.getConfigValue(),
                request.getDescription(),
                request.getCategory(),
                adminUser
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<SystemConfigResponse>builder()
                    .success(true)
                    .message("System configuration created successfully")
                    .data(newConfig)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("System config creation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<SystemConfigResponse>builder()
                    .success(false)
                    .message("System configuration creation failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Audit Logs
     * GET /api/admin/system/audit-logs
     */
    @GetMapping("/system/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long userId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateAdminSession(session);
            
            List<AuditLogResponse> auditLogs = auditLogService.getRecentAuditLogs(size)
                .stream()
                .map(this::convertToAuditLogResponse)
                .collect(java.util.stream.Collectors.toList());
            
            return ResponseEntity.ok(
                ApiResponse.<List<AuditLogResponse>>builder()
                    .success(true)
                    .message("Audit logs retrieved successfully")
                    .data(auditLogs)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get audit logs failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<AuditLogResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve audit logs")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Generate System Report
     * GET /api/admin/reports/system
     */
    @GetMapping("/reports/system")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateSystemReport(
            @RequestParam(required = false) String reportType,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateAdminSession(session);
            
            Map<String, Object> systemReport = new HashMap<>();
            
            if ("users".equals(reportType)) {
                systemReport = reportService.generateCustomUserReport();
            } else if ("performance".equals(reportType)) {
                systemReport = reportService.generateCustomPerformanceReport();
            } else if ("security".equals(reportType)) {
                systemReport = reportService.generateCustomSecurityReport();
            } else {
                // Default comprehensive system report
                systemReport.put("userStats", reportService.generateCustomUserReport());
                systemReport.put("systemHealth", getSystemHealthMetrics());
                systemReport.put("configStats", getConfigurationStatistics());
            }
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("System report generated successfully")
                    .data(systemReport)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("System report generation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("System report generation failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate admin session
     */
    private Long validateAdminSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        if (userId == null || userRole == null) {
            throw new SecurityException("Authentication required");
        }
        
        if (userRole != UserRole.IT_PERSONNEL) {
            throw new SecurityException("IT Personnel access only");
        }
        
        return userId;
    }
    
    // Helper methods (simplified for university level)
    private String getLastSystemUpdate() {
        return java.time.LocalDateTime.now().minusDays(3).toString();
    }
    
    private List<String> getSystemAlerts() {
        return java.util.Arrays.asList(
            "System backup completed successfully",
            "No critical issues detected",
            "Database performance optimal"
        );
    }
    
    private Map<String, Object> getSystemHealthMetrics() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "HEALTHY");
        health.put("uptime", "99.9%");
        health.put("lastRestart", "2024-01-15 02:00:00");
        return health;
    }
    
    private Map<String, Object> getConfigurationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalConfigurations", 45);
        stats.put("activeConfigurations", 42);
        stats.put("recentChanges", 3);
        return stats;
    }
    
    private AuditLogResponse convertToAuditLogResponse(Object auditLog) {
        // Simplified conversion - in real implementation use AuditLogMapper
        return AuditLogResponse.builder()
                .auditLogId(1L)
                .action("SYSTEM_ACTION")
                .details("System audit log")
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Health check endpoint
     * GET /api/admin/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Admin service is healthy")
                .data("System administration service is running")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
}
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("System report generated successfully")
                    .data(systemReport)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("System report generation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("System report generation failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate admin session
     */
    private Long validateAdminSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        if (userId == null || userRole == null) {
            throw new SecurityException("Authentication required");
        }
        
        if (userRole != UserRole.IT_PERSONNEL) {
            throw new SecurityException("IT Personnel access only");
        }
        
        return userId;
    }
    
    // Helper methods (simplified for university level)
    private String getLastSystemUpdate() {
        return java.time.LocalDateTime.now().minusDays(3).toString();
    }
    
    private List<String> getSystemAlerts() {
        return java.util.Arrays.asList(
            "System backup completed successfully",
            "No critical issues detected",
            "Database performance optimal"
        );
    }
    
    private Map<String, Object> getSystemHealthMetrics() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "HEALTHY");
        health.put("uptime", "99.9%");
        health.put("lastRestart", "2024-01-15 02:00:00");
        return health;
    }
    
    private Map<String, Object> getConfigurationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalConfigurations", 45);
        stats.put("activeConfigurations", 42);
        stats.put("recentChanges", 3);
        return stats;
    }
    
    private AuditLogResponse convertToAuditLogResponse(Object auditLog) {
        // Simplified conversion - in real implementation use AuditLogMapper
        return AuditLogResponse.builder().build();
    }
    
    /**
     * Health check endpoint
     * GET /api/admin/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Admin service is healthy")
                .data("System administration service is running")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
}
