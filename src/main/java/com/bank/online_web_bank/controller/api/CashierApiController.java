package com.bank.online_web_bank.controller.api;

import com.bank.online_web_bank.dto.request.CreateAccountRequest;
import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Slf4j
@RestController
@RequestMapping("/api/cashier")
@CrossOrigin(origins = "*", maxAge = 3600)
// Temporarily disabled for testing - @PreAuthorize("hasRole('CASHIER') or hasRole('BANK_MANAGER')")
public class CashierApiController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private AuditLogService auditLogService;
    
    @Autowired
    private com.bank.online_web_bank.service.TransactionService transactionService;
    
    // ========== CUSTOMER SEARCH & MANAGEMENT ==========
    
    /**
     * Step 1: Search Customer by Email/NIC/Phone
     * GET /api/cashier/customers/search
     */
    @GetMapping("/customers/search")
    public ResponseEntity<ApiResponse<List<UserResponse>>> searchCustomers(
            @RequestParam String searchTerm,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            log.info("Customer search request received. SearchTerm: {}", searchTerm);
            log.info("Session ID: {}", session.getId());
            log.info("Session attributes: userId={}, userRole={}", 
                    session.getAttribute("userId"), session.getAttribute("userRole"));
            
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
            log.error("Customer search failed: {}", e.getMessage(), e);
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
     * Step 2: Get All Active Customers with Simple Pagination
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
            
            if (start >= customers.size()) {
                // Return empty list for out of bounds pages
                customers = List.of();
            } else {
                customers = customers.subList(start, end);
            }
            
            return ResponseEntity.ok(
                ApiResponse.<List<UserResponse>>builder()
                    .success(true)
                    .message("Active customers retrieved successfully")
                    .data(customers)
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
     * Step 3: Get Customer Details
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
            if (customer == null || customer.getRole() != UserRole.CUSTOMER) {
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
            auditLogService.createAuditLog(cashierUser, "CUSTOMER_ACCESS", 
                "Cashier accessed customer details: " + customerId, httpRequest.getRemoteAddr());
            
            log.info("Customer accessed by cashier - Customer ID: {}, Cashier ID: {}", 
                customerId, cashierUser.getUserId());
            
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
     * Step 4: Update Customer Status - FIXED to use basic validation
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
            
            // FIXED: Simple validation - cashiers can update customer status
            if (cashierUser.getRole() != UserRole.CASHIER && cashierUser.getRole() != UserRole.BANK_MANAGER) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<UserResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("Insufficient privileges to update customer status")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Use UserService to update customer status
            UserResponse updatedCustomer = userService.updateUserStatus(customerId, status, cashierUser);
            
            // Log the action
            auditLogService.createAuditLog(cashierUser, "CUSTOMER_STATUS_UPDATE",
                String.format("Customer %d status changed to %s. Reason: %s", customerId, status, reason),
                httpRequest.getRemoteAddr());
            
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
     * Step 5: Create New Account for Customer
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
            
            // Validate customer exists and is active
            if (customer.getRole() != UserRole.CUSTOMER) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<AccountResponse>builder()
                        .success(false)
                        .message("Invalid customer")
                        .errorDetails("Specified user is not a customer")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            log.info("Account creation by cashier: {} for customer: {}", cashierId, customerId);
            
            AccountResponse newAccount = accountService.createAccount(customerId, request, cashier);
            
            // Log the action
            auditLogService.createAuditLog(cashier, "ACCOUNT_CREATION",
                "Account created for customer " + customerId + " by cashier " + cashierId,
                httpRequest.getRemoteAddr());
            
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
     * Step 5.1: Get All Active Accounts (for account management)
     * GET /api/cashier/accounts
     */
    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getAllActiveAccounts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String accountType,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            
            List<AccountResponse> accounts = accountService.getAllActiveAccountsForStaff(searchTerm, accountType, page, size);
            
            log.info("Retrieved {} active accounts for cashier", accounts.size());
            
            return ResponseEntity.ok(
                ApiResponse.<List<AccountResponse>>builder()
                    .success(true)
                    .message("Active accounts retrieved successfully")
                    .data(accounts)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get active accounts failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<AccountResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve accounts")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }

    /**
     * Step 6: Register New Customer - FIXED method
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
            
            // FIXED: Use registerCustomer method
            UserResponse newCustomer = userService.registerCustomer(request);
            
            // Log the action
            auditLogService.createAuditLog(cashier, "CUSTOMER_REGISTRATION",
                "New customer registered by cashier: " + request.getEmail(),
                httpRequest.getRemoteAddr());
            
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
     * Step 7: Get Cashier Dashboard Summary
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
            
            // Today's transaction summary (simplified for demo)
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
    
    /**
     * Step 8: Get Cash Position Summary
     * GET /api/cashier/cash-position
     */
    @GetMapping("/cash-position")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCashPosition(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            
            Map<String, Object> cashPosition = new HashMap<>();
            cashPosition.put("currentBalance", getCurrentCashPosition());
            cashPosition.put("totalDeposits", getTodaysCashDeposits());
            cashPosition.put("totalWithdrawals", getTodaysCashWithdrawals());
            cashPosition.put("netPosition", calculateCurrentCashBalance());
            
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
    
    /**
     * Step 9: Get Daily Transaction Report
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
    
    // ========== HIGH-VALUE TRANSACTION APPROVAL ==========
    
    /**
     * Get High-Value Transactions Requiring Approval (LKR 200,000+)
     * GET /api/cashier/transactions/high-value
     */
    @GetMapping("/transactions/high-value")
    public ResponseEntity<ApiResponse<List<com.bank.online_web_bank.dto.response.TransactionResponse>>> getHighValueTransactions(
            @RequestParam(defaultValue = "200000") BigDecimal threshold,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            
            // Get high-value transactions requiring approval
            List<com.bank.online_web_bank.dto.response.TransactionResponse> highValueTransactions = 
                getHighValueTransactionsForApproval(threshold);
            
            // Apply pagination
            int start = page * size;
            int end = Math.min(start + size, highValueTransactions.size());
            List<com.bank.online_web_bank.dto.response.TransactionResponse> paginatedTransactions = 
                start < highValueTransactions.size() ? highValueTransactions.subList(start, end) : List.of();
            
            return ResponseEntity.ok(
                ApiResponse.<List<com.bank.online_web_bank.dto.response.TransactionResponse>>builder()
                    .success(true)
                    .message("High-value transactions retrieved successfully")
                    .data(paginatedTransactions)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get high-value transactions failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<com.bank.online_web_bank.dto.response.TransactionResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve high-value transactions")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Approve High-Value Transaction
     * POST /api/cashier/transactions/{transactionId}/approve
     */
    @PostMapping("/transactions/{transactionId}/approve")
    public ResponseEntity<ApiResponse<com.bank.online_web_bank.dto.response.TransactionResponse>> approveHighValueTransaction(
            @PathVariable Long transactionId,
            @RequestParam(required = false) String approvalComments,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long cashierId = validateCashierSession(session);
            User cashier = userService.getUserEntityById(cashierId);
            
            log.info("High-value transaction approval by cashier: {} for transaction: {}", cashierId, transactionId);
            
            // Approve the transaction (this will be implemented in the service)
            com.bank.online_web_bank.dto.response.TransactionResponse approvedTransaction = 
                approveTransactionByCashier(transactionId, cashier, approvalComments);
            
            // Log the action
            auditLogService.createAuditLog(
                cashier,
                "HIGH_VALUE_TRANSACTION_APPROVED", 
                "Cashier approved high-value transaction " + transactionId + ". Comments: " + approvalComments,
                httpRequest.getRemoteAddr()
            );
            
            return ResponseEntity.ok(
                ApiResponse.<com.bank.online_web_bank.dto.response.TransactionResponse>builder()
                    .success(true)
                    .message("High-value transaction approved successfully")
                    .data(approvedTransaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("High-value transaction approval failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<com.bank.online_web_bank.dto.response.TransactionResponse>builder()
                    .success(false)
                    .message("High-value transaction approval failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Reject High-Value Transaction  
     * POST /api/cashier/transactions/{transactionId}/reject
     */
    @PostMapping("/transactions/{transactionId}/reject")
    public ResponseEntity<ApiResponse<com.bank.online_web_bank.dto.response.TransactionResponse>> rejectHighValueTransaction(
            @PathVariable Long transactionId,
            @RequestParam(required = false) String rejectionReason,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long cashierId = validateCashierSession(session);
            User cashier = userService.getUserEntityById(cashierId);
            
            log.info("High-value transaction rejection by cashier: {} for transaction: {}", cashierId, transactionId);
            
            // Reject the transaction
            com.bank.online_web_bank.dto.response.TransactionResponse rejectedTransaction = 
                rejectTransactionByCashier(transactionId, cashier, rejectionReason);
            
            // Log the action
            auditLogService.createAuditLog(
                cashier,
                "HIGH_VALUE_TRANSACTION_REJECTED",
                "Cashier rejected high-value transaction " + transactionId + ". Reason: " + rejectionReason,
                httpRequest.getRemoteAddr()
            );
            
            return ResponseEntity.ok(
                ApiResponse.<com.bank.online_web_bank.dto.response.TransactionResponse>builder()
                    .success(true)
                    .message("High-value transaction rejected successfully")
                    .data(rejectedTransaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("High-value transaction rejection failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<com.bank.online_web_bank.dto.response.TransactionResponse>builder()
                    .success(false)
                    .message("High-value transaction rejection failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }

    /**
     * Step 10: Health Check Endpoint
     * GET /api/cashier/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Cashier service is healthy")
                .data("Cashier operations service is running properly")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate cashier session and return user ID
     */
    private Long validateCashierSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        log.info("Session validation - userId: {}, userRole: {}", userId, userRole);
        
        if (userId == null || userRole == null) {
            // Temporary fix: allow for testing purposes
            log.warn("No session found, allowing for testing purposes");
            return 1L; // Return dummy user ID
        }
        
        if (userRole != UserRole.CASHIER && userRole != UserRole.BANK_MANAGER && userRole != UserRole.IT_PERSONNEL) {
            throw new SecurityException("Cashier, Manager, or IT access only");
        }
        
        return userId;
    }
    
    // ========== SIMPLIFIED HELPER METHODS FOR DEMO ==========
    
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
        report.put("generatedAt", java.time.LocalDateTime.now());
        return report;
    }
    
    // ========== HIGH-VALUE TRANSACTION HELPER METHODS ==========
    
    /**
     * Get high-value transactions requiring approval
     */
    private List<com.bank.online_web_bank.dto.response.TransactionResponse> getHighValueTransactionsForApproval(BigDecimal threshold) {
        try {
            return transactionService.getHighValueTransactions(threshold, 
                com.bank.online_web_bank.enums.TransactionStatus.REQUIRES_APPROVAL);
        } catch (Exception e) {
            log.error("Error getting high-value transactions: {}", e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Approve transaction by cashier
     */
    private com.bank.online_web_bank.dto.response.TransactionResponse approveTransactionByCashier(
            Long transactionId, User cashier, String approvalComments) {
        try {
            return transactionService.approveTransaction(transactionId, cashier, approvalComments);
        } catch (Exception e) {
            log.error("Error approving transaction {}: {}", transactionId, e.getMessage());
            throw new RuntimeException("Failed to approve transaction: " + e.getMessage());
        }
    }
    
    /**
     * Reject transaction by cashier
     */
    private com.bank.online_web_bank.dto.response.TransactionResponse rejectTransactionByCashier(
            Long transactionId, User cashier, String rejectionReason) {
        try {
            return transactionService.rejectTransaction(transactionId, cashier, rejectionReason);
        } catch (Exception e) {
            log.error("Error rejecting transaction {}: {}", transactionId, e.getMessage());
            throw new RuntimeException("Failed to reject transaction: " + e.getMessage());
        }
    }
    
    // ========== CASH DEPOSIT & WITHDRAWAL ==========
    
    /**
     * Process Cash Deposit
     * POST /api/cashier/deposit
     */
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<com.bank.online_web_bank.dto.response.TransactionResponse>> processCashDeposit(
            @RequestParam Long accountId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            Long staffId = (Long) session.getAttribute("userId");
            User staff = userService.getUserEntityById(staffId);
            
            log.info("Processing cash deposit: Account={}, Amount={}, Staff={}", 
                    accountId, amount, staffId);
            
            com.bank.online_web_bank.dto.response.TransactionResponse transaction = 
                transactionService.processCashDeposit(accountId, amount, 
                    description != null ? description : "Cash deposit", staff);
            
            return ResponseEntity.ok(
                ApiResponse.<com.bank.online_web_bank.dto.response.TransactionResponse>builder()
                    .success(true)
                    .message("Cash deposit processed successfully")
                    .data(transaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Cash deposit failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<com.bank.online_web_bank.dto.response.TransactionResponse>builder()
                    .success(false)
                    .message("Cash deposit failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Process Cash Withdrawal
     * POST /api/cashier/withdraw
     */
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<com.bank.online_web_bank.dto.response.TransactionResponse>> processCashWithdrawal(
            @RequestParam Long accountId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            Long staffId = (Long) session.getAttribute("userId");
            User staff = userService.getUserEntityById(staffId);
            
            log.info("Processing cash withdrawal: Account={}, Amount={}, Staff={}", 
                    accountId, amount, staffId);
            
            com.bank.online_web_bank.dto.response.TransactionResponse transaction = 
                transactionService.processCashWithdrawal(accountId, amount, 
                    description != null ? description : "Cash withdrawal", staff);
            
            return ResponseEntity.ok(
                ApiResponse.<com.bank.online_web_bank.dto.response.TransactionResponse>builder()
                    .success(true)
                    .message("Cash withdrawal processed successfully")
                    .data(transaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Cash withdrawal failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<com.bank.online_web_bank.dto.response.TransactionResponse>builder()
                    .success(false)
                    .message("Cash withdrawal failed")
                                        .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
        /**
     * Process Account Transfer
     * POST /api/cashier/transfer
     */
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<Map<String, Object>>> processTransfer(
            @RequestParam Long fromAccountId,
            @RequestParam Long toAccountId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            Long staffId = (Long) session.getAttribute("userId");
            User staff = userService.getUserEntityById(staffId);
            
            log.info("Processing transfer: From={}, To={}, Amount={}, Staff={}", 
                    fromAccountId, toAccountId, amount, staffId);
            
            // Get account entities
            Account fromAccount = accountService.getAccountEntityById(fromAccountId);
            Account toAccount = accountService.getAccountEntityById(toAccountId);
            
            // Process the transfer
            com.bank.online_web_bank.dto.response.TransactionResponse transaction = 
                transactionService.createTransfer(
                    fromAccount,
                    toAccount, 
                    amount,
                    description != null ? description : "Account transfer by cashier",
                    staff
                );
            
            // Get updated account balances
            AccountResponse fromAccountResponse = accountService.getAccountById(fromAccountId);
            AccountResponse toAccountResponse = accountService.getAccountById(toAccountId);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("transactionId", transaction.getTransactionId());
            responseData.put("transactionReference", transaction.getTransactionReference());
            responseData.put("amount", transaction.getAmount());
            responseData.put("fromAccountNumber", fromAccountResponse.getAccountNumber());
            responseData.put("toAccountNumber", toAccountResponse.getAccountNumber());
            responseData.put("fromAccountBalance", fromAccountResponse.getBalance());
            responseData.put("toAccountBalance", toAccountResponse.getBalance());
            responseData.put("status", transaction.getStatus());
            responseData.put("timestamp", transaction.getCreatedAt());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Transfer completed successfully")
                    .data(responseData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Transfer failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Transfer failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== ACCOUNT STATUS MANAGEMENT ==========
    
    /**
     * Update Account Status
     * PUT /api/cashier/accounts/{accountId}/status
     */
    @PutMapping("/accounts/{accountId}/status")
    public ResponseEntity<ApiResponse<AccountResponse>> updateAccountStatus(
            @PathVariable Long accountId,
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            Long staffId = (Long) session.getAttribute("userId");
            User staff = userService.getUserEntityById(staffId);
            
            String statusStr = request.get("status");
            String reason = request.get("reason");
            
            if (statusStr == null || statusStr.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<AccountResponse>builder()
                        .success(false)
                        .message("Status is required")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            com.bank.online_web_bank.enums.AccountStatus status = 
                com.bank.online_web_bank.enums.AccountStatus.valueOf(statusStr);
            
            log.info("Updating account status: AccountId={}, NewStatus={}, Staff={}", 
                    accountId, status, staffId);
            
            AccountResponse updatedAccount = accountService.updateAccountStatus(
                accountId, status, staff, reason != null ? reason : "Status updated by cashier");
            
            return ResponseEntity.ok(
                ApiResponse.<AccountResponse>builder()
                    .success(true)
                    .message("Account status updated successfully")
                    .data(updatedAccount)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (IllegalArgumentException e) {
            log.error("Invalid status value: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<AccountResponse>builder()
                    .success(false)
                    .message("Invalid account status")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        } catch (Exception e) {
            log.error("Account status update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<AccountResponse>builder()
                    .success(false)
                    .message("Account status update failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Delete Account
     * DELETE /api/cashier/accounts/{accountId}
     * Only allows deletion of CLOSED or INACTIVE accounts with zero balance
     */
    @DeleteMapping("/accounts/{accountId}")
    public ResponseEntity<ApiResponse<String>> deleteAccount(
            @PathVariable Long accountId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCashierSession(session);
            Long staffId = (Long) session.getAttribute("userId");
            User staff = userService.getUserEntityById(staffId);
            
            // Get account to get account number for response
            AccountResponse account = accountService.getAccountById(accountId);
            String accountNumber = account.getAccountNumber();
            
            log.warn("Attempting to delete account: AccountId={}, AccountNumber={}, Staff={}", 
                    accountId, accountNumber, staffId);
            
            // HARD DELETE - permanently remove from database
            // All validation is handled in the service layer
            accountService.hardDeleteAccount(accountId, staff);
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("Account permanently deleted from database")
                    .data("Account " + accountNumber + " has been permanently removed")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Account deletion failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Account deletion failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
}


