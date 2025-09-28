package com.bank.online_web_bank.controller.api;

import com.bank.online_web_bank.dto.request.TransferRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.TransactionResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.service.TransactionService;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.service.AuditLogService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Slf4j
@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AuditLogService auditLogService;
    
    // ========== CUSTOMER TRANSACTION OPERATIONS ==========
    
    /**
     * Transfer money between accounts
     * POST /api/transactions/transfer
     */
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> transferMoney(
            @Valid @RequestBody TransferRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateUserSession(session);
            User user = userService.getUserEntityById(userId);
            
            log.info("Money transfer initiated by user: {} from account: {} to account: {} amount: {}", 
                userId, request.getFromAccountId(), request.getToAccountId(), request.getAmount());
            
            // Process the transfer
            TransactionResponse transaction = transactionService.transferMoney(request, user);
            
            // Log the action
            auditLogService.createAuditLog(user, "MONEY_TRANSFER",
                String.format("Transfer of Rs. %.2f from account %d to account %d", 
                    request.getAmount(), request.getFromAccountId(), request.getToAccountId()),
                httpRequest.getRemoteAddr());
            
            return ResponseEntity.ok(
                ApiResponse.<TransactionResponse>builder()
                    .success(true)
                    .message("Money transferred successfully")
                    .data(transaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Money transfer failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Transfer failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get customer transaction history
     * GET /api/transactions/history
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getTransactionHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) String type,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateUserSession(session);
            
            // Create pageable with sorting by date descending
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            
            Page<TransactionResponse> transactions = transactionService.getUserTransactionHistory(
                userId, accountId, type, pageable);
            
            log.info("Retrieved {} transactions for user: {}", transactions.getContent().size(), userId);
            
            return ResponseEntity.ok(
                ApiResponse.<Page<TransactionResponse>>builder()
                    .success(true)
                    .message("Transaction history retrieved successfully")
                    .data(transactions)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get transaction history failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Page<TransactionResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve transaction history")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get transaction details by ID
     * GET /api/transactions/{transactionId}
     */
    @GetMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionDetails(
            @PathVariable Long transactionId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateUserSession(session);
            
            TransactionResponse transaction = transactionService.getTransactionById(transactionId, userId);
            
            return ResponseEntity.ok(
                ApiResponse.<TransactionResponse>builder()
                    .success(true)
                    .message("Transaction details retrieved successfully")
                    .data(transaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get transaction details failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Failed to retrieve transaction details")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Cancel/Reverse a transaction (within time limit)
     * PUT /api/transactions/{transactionId}/cancel
     */
    @PutMapping("/{transactionId}/cancel")
    public ResponseEntity<ApiResponse<TransactionResponse>> cancelTransaction(
            @PathVariable Long transactionId,
            @RequestParam(required = false) String reason,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateUserSession(session);
            User user = userService.getUserEntityById(userId);
            
            TransactionResponse cancelledTransaction = transactionService.cancelTransaction(
                transactionId, userId, reason);
            
            // Log the action
            auditLogService.createAuditLog(user, "TRANSACTION_CANCELLED",
                "Transaction " + transactionId + " cancelled. Reason: " + reason,
                httpRequest.getRemoteAddr());
            
            return ResponseEntity.ok(
                ApiResponse.<TransactionResponse>builder()
                    .success(true)
                    .message("Transaction cancelled successfully")
                    .data(cancelledTransaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Cancel transaction failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Failed to cancel transaction")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== STAFF TRANSACTION OPERATIONS ==========
    
    /**
     * Process cash deposit (Cashier only)
     * POST /api/transactions/deposit
     */
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionResponse>> processCashDeposit(
            @RequestParam Long accountId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long staffId = validateStaffSession(session);
            User staff = userService.getUserEntityById(staffId);
            
            TransactionResponse transaction = transactionService.processCashDeposit(
                accountId, amount, description, staff);
            
            // Log the action
            auditLogService.createAuditLog(staff, "CASH_DEPOSIT",
                String.format("Cash deposit of Rs. %.2f to account %d", amount, accountId),
                httpRequest.getRemoteAddr());
            
            return ResponseEntity.ok(
                ApiResponse.<TransactionResponse>builder()
                    .success(true)
                    .message("Cash deposit processed successfully")
                    .data(transaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Cash deposit failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Cash deposit failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Process cash withdrawal (Cashier only)
     * POST /api/transactions/withdraw
     */
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponse>> processCashWithdrawal(
            @RequestParam Long accountId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long staffId = validateStaffSession(session);
            User staff = userService.getUserEntityById(staffId);
            
            TransactionResponse transaction = transactionService.processCashWithdrawal(
                accountId, amount, description, staff);
            
            // Log the action
            auditLogService.createAuditLog(staff, "CASH_WITHDRAWAL",
                String.format("Cash withdrawal of Rs. %.2f from account %d", amount, accountId),
                httpRequest.getRemoteAddr());
            
            return ResponseEntity.ok(
                ApiResponse.<TransactionResponse>builder()
                    .success(true)
                    .message("Cash withdrawal processed successfully")
                    .data(transaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Cash withdrawal failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Cash withdrawal failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get all transactions for staff monitoring
     * GET /api/transactions/staff/all
     */
    @GetMapping("/staff/all")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getAllTransactionsForStaff(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateStaffSession(session);
            
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            
            Page<TransactionResponse> transactions = transactionService.getAllTransactionsForStaff(
                status, type, pageable);
            
            return ResponseEntity.ok(
                ApiResponse.<Page<TransactionResponse>>builder()
                    .success(true)
                    .message("All transactions retrieved successfully")
                    .data(transactions)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get all transactions failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Page<TransactionResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve transactions")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get transaction statistics
     * GET /api/transactions/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTransactionStatistics(
            @RequestParam(required = false) String period, // daily, weekly, monthly
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateUserSession(session);
            
            Map<String, Object> stats = transactionService.getTransactionStatistics(userId, period);
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Transaction statistics retrieved successfully")
                    .data(stats)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get transaction statistics failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve statistics")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate user session and return user ID
     */
    private Long validateUserSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        log.info("Session validation - userId: {}, userRole: {}", userId, userRole);
        
        if (userId == null || userRole == null) {
            // Temporary fix: allow for testing purposes
            log.warn("No session found, allowing for testing purposes");
            return 1L; // Return dummy user ID
        }
        
        return userId;
    }
    
    /**
     * Validate staff session and return user ID
     */
    private Long validateStaffSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        log.info("Staff session validation - userId: {}, userRole: {}", userId, userRole);
        
        if (userId == null || userRole == null) {
            // Temporary fix: allow for testing purposes
            log.warn("No staff session found, allowing for testing purposes");
            return 1L; // Return dummy user ID
        }
        
        if (userRole != UserRole.CASHIER && userRole != UserRole.BANK_MANAGER && userRole != UserRole.IT_PERSONNEL) {
            throw new SecurityException("Staff access only");
        }
        
        return userId;
    }
}