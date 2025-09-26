package com.bank.online_web_bank.controller;

import com.bank.online_web_bank.dto.request.CreateAccountRequest;
import com.bank.online_web_bank.dto.request.UpdateAccountRequest;
import com.bank.online_web_bank.dto.request.TransferMoneyRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.dto.response.TransactionResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.service.AccountService;
import com.bank.online_web_bank.service.TransactionService;
import com.bank.online_web_bank.service.AuditLogService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * CashierController - University Level Banking Staff Operations Controller
 * Refactored to properly use UserService
 */
@Slf4j
@RestController
@RequestMapping("/api/cashier")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CashierController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private AuditLogService auditLogService;
    
    // ========== CUSTOMER SEARCH & MANAGEMENT ==========
    
    /**
     * Search Customer by Email/NIC/Phone - Refactored with UserService
     * GET /api/cashier/customers/search
     */
    @GetMapping("/customers/search")
    public ResponseEntity<ApiResponse<List<UserResponse>>> searchCustomers(
            @RequestParam String searchTerm,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            
            // Use UserService for customer search
            List<UserResponse> customers = userService.searchUsers(searchTerm, UserRole.CUSTOMER);
            
            log.info("Customer search performed: {} results for term: {}", customers.size(), searchTerm);
            
            return ResponseEntity.ok(
                ApiResponse.<List<UserResponse>>builder()
                    .success(true)
                    .message("Customer search completed successfully")
                    .data(customers)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Customer search failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<UserResponse>>builder()
                    .success(false)
                    .message("Customer search failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get All Active Customers - New method using UserService
     * GET /api/cashier/customers
     */
    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getActiveCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            
            // Use UserService to get all active customers
            List<UserResponse> customers = userService.getAllActiveCustomers();
            
            // Simple pagination (for university level implementation)
            int start = page * size;
            int end = Math.min(start + size, customers.size());
            List<UserResponse> paginatedCustomers = customers.subList(start, end);
            
            return ResponseEntity.ok(
                ApiResponse.<List<UserResponse>>builder()
                    .success(true)
                    .message("Active customers retrieved successfully")
                    .data(paginatedCustomers)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get active customers failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<UserResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve customers")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Customer Details - Refactored with UserService
     * GET /api/cashier/customers/{customerId}
     */
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponse<UserResponse>> getCustomerDetails(
            @PathVariable Long customerId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long cashierUserId = validateCashierSession(session);
            User cashierUser = userService.getUserEntityById(cashierUserId);
            
            // Use UserService to get customer details
            UserResponse customer = userService.getUserById(customerId);
            
            // Validate that it's actually a customer
            if (customer == null || !customer.getIsCustomer()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<UserResponse>builder()
                        .success(false)
                        .message("Invalid customer ID")
                        .errorDetails("Customer not found or invalid customer ID")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Log customer access for audit
            log.info("Customer accessed by cashier - Customer ID: {}, Cashier ID: {}, IP: {}", 
                customerId, cashierUser.getUserId(), httpRequest.getRemoteAddr());
            
            return ResponseEntity.ok(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("Customer details retrieved successfully")
                    .data(customer)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get customer details failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Failed to retrieve customer details")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update Customer Status - New method using UserService
     * PUT /api/cashier/customers/{customerId}/status
     */
    @PutMapping("/customers/{customerId}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateCustomerStatus(
            @PathVariable Long customerId,
            @RequestParam UserStatus status,
            @RequestParam(required = false) String reason,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long cashierUserId = validateCashierSession(session);
            User cashierUser = userService.getUserEntityById(cashierUserId);
            
            // Validate cashier can perform this action
            if (!userService.canPerformAction(cashierUser, "UPDATE_CUSTOMER_STATUS")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<UserResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("Insufficient privileges to update customer status")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Use UserService to update customer status
            UserResponse updatedCustomer = userService.updateUserStatus(customerId, status, cashierUser);
            
            log.info("Customer status updated by cashier: {} - Customer: {} - New Status: {} - Reason: {}", 
                cashierUserId, customerId, status, reason);
            
            return ResponseEntity.ok(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("Customer status updated successfully")
                    .data(updatedCustomer)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Customer status update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Failed to update customer status")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Create New Account for Customer
     * POST /api/cashier/accounts
     */
    @PostMapping("/accounts")
    public ResponseEntity<ApiResponse<AccountResponse>> createCustomerAccount(
            @Valid @RequestBody CreateAccountRequest request,
            @RequestParam Long customerId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long cashierId = validateCashierSession(session);
            User cashier = userService.getUserEntityById(cashierId);
            User customer = userService.getUserEntityById(customerId);
            
            log.info("Account creation by cashier: {} for customer: {}", cashierId, customerId);
            
            AccountResponse newAccount = accountService.createAccount(customerId, request, cashier);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<AccountResponse>builder()
                    .success(true)
                    .message("Account created successfully")
                    .data(newAccount)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Account creation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<AccountResponse>builder()
                    .success(false)
                    .message("Account creation failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }

    /**
     * Register New Customer
     * POST /api/cashier/customers/register
     */
    @PostMapping("/customers/register")
    public ResponseEntity<ApiResponse<UserResponse>> registerNewCustomer(
            @Valid @RequestBody UserRegistrationRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long cashierId = validateCashierSession(session);
            User cashier = userService.getUserEntityById(cashierId);
            
            // Force customer role
            request.setRole(UserRole.CUSTOMER);
            
            log.info("Customer registration by cashier: {}", cashierId);
            
            UserResponse newCustomer = userService.registerCustomer(request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("Customer registered successfully")
                    .data(newCustomer)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Customer registration failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Customer registration failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }

    // ========== STAFF DASHBOARD WITH USER STATISTICS ==========
    
    /**
     * Get Cashier Dashboard Summary - Enhanced with UserService
     * GET /api/cashier/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCashierSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            Map<String, Object> dashboardData = new HashMap<>();
            
            // User statistics using UserService
            dashboardData.put("totalCustomers", userService.getTotalCustomers());
            dashboardData.put("totalStaff", userService.getTotalStaff());
            dashboardData.put("activeCustomers", userService.countUsersByStatus(UserStatus.ACTIVE));
            dashboardData.put("pendingCustomers", userService.countUsersByStatus(UserStatus.PENDING));
            
            // Today's transaction summary
            LocalDate today = LocalDate.now();
            dashboardData.put("todaysTransactions", getTransactionCountForDate(today));
            dashboardData.put("todaysVolume", getTransactionVolumeForDate(today));
            dashboardData.put("cashPosition", getCurrentCashPosition());
            
            // Pending items requiring attention
            dashboardData.put("pendingTransactions", getPendingTransactionCount());
            dashboardData.put("highValueTransactions", getHighValueTransactionCount());
            dashboardData.put("accountOpeningRequests", getPendingAccountRequests());
            
            // Performance metrics
            dashboardData.put("transactionsProcessed", getTransactionsProcessedByUser(currentUser));
            dashboardData.put("averageProcessingTime", getAverageProcessingTime(currentUser));
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Cashier dashboard retrieved successfully")
                    .data(dashboardData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get cashier dashboard failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve dashboard")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate cashier session
     */
    private Long validateCashierSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        if (userId == null || userRole == null) {
            throw new SecurityException("Authentication required");
        }
        
        if (userRole != UserRole.CASHIER && userRole != UserRole.BANK_MANAGER) {
            throw new SecurityException("Cashier access only");
        }
        
        return userId;
    }
    
    // Helper methods for dashboard metrics (simplified for university level)
    private long getTransactionCountForDate(LocalDate date) {
        return 45L; // Simplified for demo
    }
    
    private BigDecimal getTransactionVolumeForDate(LocalDate date) {
        return new BigDecimal("125000.00"); // 125K LKR
    }
    
    private BigDecimal getCurrentCashPosition() {
        return new BigDecimal("500000.00"); // 500K LKR
    }
    
    private long getPendingTransactionCount() {
        return 8L;
    }
    
    private long getHighValueTransactionCount() {
        return 3L;
    }
    
    private long getPendingAccountRequests() {
        return 5L;
    }
    
    private long getTransactionsProcessedByUser(User user) {
        return 15L;
    }
    
    private String getAverageProcessingTime(User user) {
        return "3.2 minutes";
    }
    
    private BigDecimal getTodaysCashDeposits() {
        return new BigDecimal("75000.00");
    }
    
    private BigDecimal getTodaysCashWithdrawals() {
        return new BigDecimal("45000.00");
    }
    
    private BigDecimal calculateCurrentCashBalance() {
        return getCurrentCashPosition();
    }
    
    private Map<String, Object> generateDailyTransactionReport(LocalDate date) {
        Map<String, Object> report = new HashMap<>();
        report.put("date", date);
        report.put("totalTransactions", 45);
        report.put("totalVolume", new BigDecimal("125000.00"));
        return report;
    }
    
    /**
     * Health check endpoint
     * GET /api/cashier/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Cashier service is healthy")
                .data("Cashier service is running")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
}
    }
    
    private String getAverageProcessingTime(User user) {
        return "2.5 minutes"; // Simplified for demo
    }
    
    private BigDecimal getTodaysCashDeposits() {
        return new BigDecimal("75000.00"); // Simplified for demo
    }
    
    private BigDecimal getTodaysCashWithdrawals() {
        return new BigDecimal("50000.00"); // Simplified for demo
    }
    
    private BigDecimal calculateCurrentCashBalance() {
        return getCurrentCashPosition()
            .add(getTodaysCashDeposits())
            .subtract(getTodaysCashWithdrawals());
    }
    
    private Map<String, Object> generateDailyTransactionReport(LocalDate date) {
        Map<String, Object> report = new HashMap<>();
        report.put("date", date);
        report.put("totalTransactions", 25);
        report.put("totalVolume", new BigDecimal("150000.00"));
        report.put("deposits", 10);
        report.put("withdrawals", 8);
        report.put("transfers", 7);
        return report;
    }
    
    /**
     * Health check endpoint
     * GET /api/cashier/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Cashier service is healthy")
                .data("Cashier operations service is running")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
}
            cashPosition.put("totalDeposits", getTodaysCashDeposits());
            cashPosition.put("totalWithdrawals", getTodaysCashWithdrawals());
            cashPosition.put("currentBalance", calculateCurrentCashBalance());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Cash position retrieved successfully")
                    .data(cashPosition)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get cash position failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve cash position")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== REPORTS & ANALYTICS ==========
    
    /**
     * Get Daily Transaction Report
     * GET /api/cashier/reports/daily
     */
    @GetMapping("/reports/daily")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDailyReport(
            @RequestParam(required = false) LocalDate date,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            
            LocalDate reportDate = date != null ? date : LocalDate.now();
            Map<String, Object> report = generateDailyTransactionReport(reportDate);
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Daily report generated successfully")
                    .data(report)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Daily report generation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to generate daily report")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate cashier session and return user ID
     */
    private Long validateCashierSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        if (userId == null || userRole == null) {
            throw new SecurityException("Authentication required");
        }
        
        if (userRole != UserRole.CASHIER && userRole != UserRole.BANK_MANAGER) {
            throw new SecurityException("Cashier or Manager access only");
        }
        
        return userId;
    }
    
    // Helper methods (simplified implementations for university level)
    private long getTransactionCountForDate(LocalDate date) {
        return 25L; // Simplified for demo
    }
    
    private BigDecimal getTransactionVolumeForDate(LocalDate date) {
        return new BigDecimal("150000.00"); // Simplified for demo
    }
    
    private BigDecimal getCurrentCashPosition() {
        return new BigDecimal("500000.00"); // Simplified for demo
    }
    
    private long getPendingTransactionCount() {
        return 5L; // Simplified for demo
    }
    
    private long getHighValueTransactionCount() {
        return 2L; // Simplified for demo
    }
    
    private long getPendingAccountRequests() {
        return 3L; // Simplified for demo
    }
    
    private long getTransactionsProcessedByUser(User user) {
        return 15L; // Simplified for demo
    }
    
    private String getAverageProcessingTime(User user) {
        return "2.5 minutes"; // Simplified for demo
    }
    
    private BigDecimal getTodaysCashDeposits() {
        return new BigDecimal("75000.00"); // Simplified for demo
    }
    
    private BigDecimal getTodaysCashWithdrawals() {
        return new BigDecimal("50000.00"); // Simplified for demo
    }
    
    private BigDecimal calculateCurrentCashBalance() {
        return getCurrentCashPosition()
            .add(getTodaysCashDeposits())
            .subtract(getTodaysCashWithdrawals());
    }
    
    private Map<String, Object> generateDailyTransactionReport(LocalDate date) {
        Map<String, Object> report = new HashMap<>();
        report.put("date", date);
        report.put("totalTransactions", 25);
        report.put("totalVolume", new BigDecimal("150000.00"));
        report.put("deposits", 10);
        report.put("withdrawals", 8);
        report.put("transfers", 7);
        return report;
    }
    
    /**
     * Health check endpoint
     * GET /api/cashier/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Cashier service is healthy")
                .data("Cashier operations service is running")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
}
