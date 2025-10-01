package com.bank.online_web_bank.controller.api;

import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.CustomerSettingsResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.service.CustomerSettingsService;
import com.bank.online_web_bank.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/bank-manager/settings")
@CrossOrigin(origins = "*", maxAge = 3600)
public class BankManagerSettingsController {
    
    @Autowired
    private CustomerSettingsService customerSettingsService;
    
    @Autowired
    private UserService userService;
    
    /**
     * Get pending limit requests
     * GET /api/manager/settings/pending-requests
     */
    @GetMapping("/pending-requests")
    public ResponseEntity<ApiResponse<List<CustomerSettingsResponse>>> getPendingRequests(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            List<CustomerSettingsResponse> pendingRequests = customerSettingsService.getPendingLimitRequests();
            
            log.info("Retrieved {} pending limit requests", pendingRequests.size());
            
            return ResponseEntity.ok(
                ApiResponse.<List<CustomerSettingsResponse>>builder()
                    .success(true)
                    .message("Pending requests retrieved successfully")
                    .data(pendingRequests)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get pending requests failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<CustomerSettingsResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve pending requests")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get all customer settings (for manager review)
     * GET /api/manager/settings/all-customers
     */
    @GetMapping("/all-customers")
    public ResponseEntity<ApiResponse<List<CustomerSettingsResponse>>> getAllCustomerSettings(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            List<CustomerSettingsResponse> pendingRequests = customerSettingsService.getPendingLimitRequests();
            
            log.info("Retrieved {} customer settings for manager review", pendingRequests.size());
            
            return ResponseEntity.ok(
                ApiResponse.<List<CustomerSettingsResponse>>builder()
                    .success(true)
                    .message("Customer settings retrieved successfully")
                    .data(pendingRequests)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get all customer settings failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<CustomerSettingsResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve customer settings")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Approve limit update request
     * POST /api/manager/settings/approve/{settingsId}
     */
    @PostMapping("/approve/{settingsId}")
    public ResponseEntity<ApiResponse<CustomerSettingsResponse>> approveLimitRequest(
            @PathVariable Long settingsId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long managerId = validateManagerSession(session);
            User manager = userService.getUserEntityById(managerId);
            
            CustomerSettingsResponse settings = customerSettingsService.approveLimitUpdate(settingsId, manager, "Approved by manager");
            
            log.info("Manager {} approved limit request {}", managerId, settingsId);
            
            return ResponseEntity.ok(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(true)
                    .message("Limit request approved successfully")
                    .data(settings)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Approve limit request failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(false)
                    .message("Failed to approve limit request")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get approved limit requests
     * GET /api/bank-manager/settings/approved-requests
     */
    @GetMapping("/approved-requests")
    public ResponseEntity<ApiResponse<List<CustomerSettingsResponse>>> getApprovedRequests(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            List<CustomerSettingsResponse> approvedRequests = customerSettingsService.getApprovedRequests();
            
            log.info("Retrieved {} approved limit requests", approvedRequests.size());
            
            return ResponseEntity.ok(
                ApiResponse.<List<CustomerSettingsResponse>>builder()
                    .success(true)
                    .message("Approved requests retrieved successfully")
                    .data(approvedRequests)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get approved requests failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<CustomerSettingsResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve approved requests")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get rejected limit requests
     * GET /api/bank-manager/settings/rejected-requests
     */
    @GetMapping("/rejected-requests")
    public ResponseEntity<ApiResponse<List<CustomerSettingsResponse>>> getRejectedRequests(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            List<CustomerSettingsResponse> rejectedRequests = customerSettingsService.getRejectedRequests();
            
            log.info("Retrieved {} rejected limit requests", rejectedRequests.size());
            
            return ResponseEntity.ok(
                ApiResponse.<List<CustomerSettingsResponse>>builder()
                    .success(true)
                    .message("Rejected requests retrieved successfully")
                    .data(rejectedRequests)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get rejected requests failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<CustomerSettingsResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve rejected requests")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }

    /**
     * Reject limit update request
     * POST /api/manager/settings/reject/{settingsId}
     */
    @PostMapping("/reject/{settingsId}")
    public ResponseEntity<ApiResponse<CustomerSettingsResponse>> rejectLimitRequest(
            @PathVariable Long settingsId,
            @RequestParam(required = false) String reason,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long managerId = validateManagerSession(session);
            User manager = userService.getUserEntityById(managerId);
            
            CustomerSettingsResponse settings = customerSettingsService.rejectLimitUpdate(settingsId, manager, reason);
            
            log.info("Manager {} rejected limit request {} with reason: {}", managerId, settingsId, reason);
            
            return ResponseEntity.ok(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(true)
                    .message("Limit request rejected successfully")
                    .data(settings)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Reject limit request failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(false)
                    .message("Failed to reject limit request")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get customer settings by customer ID
     * GET /api/manager/settings/customer/{customerId}
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<CustomerSettingsResponse>> getCustomerSettingsById(
            @PathVariable Long customerId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            CustomerSettingsResponse settings = customerSettingsService.getCustomerSettings(customerId);
            
            return ResponseEntity.ok(
                ApiResponse.<CustomerSettingsResponse>builder()
                    .success(true)
                    .message("Customer settings retrieved successfully")
                    .data(settings)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get customer settings by ID failed: {}", e.getMessage());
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
     * Get statistics about limit requests
     * GET /api/manager/settings/statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<LimitRequestStatistics>> getLimitRequestStatistics(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            long pendingCount = customerSettingsService.getPendingRequestsCount();
            long approvedCount = customerSettingsService.getApprovedRequestsCount();
            long rejectedCount = customerSettingsService.getRejectedRequestsCount();
            
            LimitRequestStatistics statistics = LimitRequestStatistics.builder()
                .pendingCount((int) pendingCount)
                .approvedCount((int) approvedCount)
                .rejectedCount((int) rejectedCount)
                .totalCount((int) (pendingCount + approvedCount + rejectedCount))
                .build();
            
            return ResponseEntity.ok(
                ApiResponse.<LimitRequestStatistics>builder()
                    .success(true)
                    .message("Statistics retrieved successfully")
                    .data(statistics)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get limit request statistics failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LimitRequestStatistics>builder()
                    .success(false)
                    .message("Failed to retrieve statistics")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Validate manager session and return user ID
     */
    private Long validateManagerSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        log.debug("Manager session validation - userId: {}, userRole: {}", userId, userRole);
        
        if (userId == null || userRole == null) {
            // Temporary fix for testing
            log.warn("No manager session found, allowing for testing purposes");
            return 2L; // Return dummy manager ID
        }
        
        if (userRole != UserRole.BANK_MANAGER && userRole != UserRole.IT_PERSONNEL) {
            throw new SecurityException("Manager access only");
        }
        
        return userId;
    }
    
    /**
     * Statistics DTO for limit requests
     */
    @lombok.Data
    @lombok.Builder
    public static class LimitRequestStatistics {
        private int pendingCount;
        private int approvedCount;
        private int rejectedCount;
        private int totalCount;
    }
}