package com.bank.online_web_bank.controller.api;

import com.bank.online_web_bank.dto.request.CreateLoanProductRequest;
import com.bank.online_web_bank.dto.request.UpdateLoanProductRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.LoanResponse;
import com.bank.online_web_bank.dto.response.LoanProductResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.LoanStatus;
import com.bank.online_web_bank.enums.LoanType;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.service.LoanService;
import com.bank.online_web_bank.service.LoanProductService;
import com.bank.online_web_bank.service.KYCDocumentService;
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
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Slf4j
@RestController
@RequestMapping("/api/loan")
@CrossOrigin(origins = "*", maxAge = 3600)
public class LoanApiController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private LoanService loanService;
    
    @Autowired
    private LoanProductService loanProductService;
    
    @Autowired
    private KYCDocumentService kycDocumentService;
    
    @Autowired
    private AuditLogService auditLogService;
    
    // ========== LOAN OFFICER DASHBOARD ==========
    
    /**
     * Get Loan Officer Dashboard - Using only existing service methods
     * GET /api/loan-officer/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLoanOfficerDashboard(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Map<String, Object> dashboardData = new HashMap<>();
            
            dashboardData.put("pendingApplications", loanService.countLoansByStatus(LoanStatus.PENDING));
            dashboardData.put("underReview", loanService.countLoansByStatus(LoanStatus.UNDER_REVIEW));
            dashboardData.put("activeLoans", loanService.countLoansByStatus(LoanStatus.ACTIVE));
            dashboardData.put("defaultedLoans", loanService.countLoansByStatus(LoanStatus.DEFAULTED));
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Loan officer dashboard retrieved successfully")
                    .data(dashboardData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loan officer dashboard failed: {}", e.getMessage());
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
    
    // ========== LOAN APPLICATION PROCESSING ==========
    
    /**
     * Get All Loan Applications - Using existing getLoansByDateRange or combination of status queries
     * GET /api/loan/applications
     */
    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getAllApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) LoanType loanType,
            @RequestParam(required = false) LoanStatus status,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateLoanOfficerSession(session);
            
            Pageable pageable = PageRequest.of(page, size);
            List<LoanResponse> applications;
            
            if (status != null) {
                // Get applications by specific status
                Page<LoanResponse> loanPage = loanService.getLoansByStatus(status, pageable);
                applications = loanPage.getContent();
            } else if (loanType != null) {
                // Get applications by loan type
                applications = loanService.getLoansByType(loanType);
                // Apply pagination manually for type-based queries
                int start = page * size;
                int end = Math.min(start + size, applications.size());
                applications = applications.subList(start, Math.min(end, applications.size()));
            } else {
                // Get all applications by combining different statuses
                List<LoanResponse> allApplications = new java.util.ArrayList<>();
                for (LoanStatus loanStatus : LoanStatus.values()) {
                    try {
                        Page<LoanResponse> statusPage = loanService.getLoansByStatus(loanStatus, PageRequest.of(0, 1000));
                        allApplications.addAll(statusPage.getContent());
                    } catch (Exception e) {
                        // Continue if a status fails
                        log.warn("Failed to fetch loans for status {}: {}", loanStatus, e.getMessage());
                    }
                }
                
                // Sort by creation date (assuming newest first)
                applications = allApplications.stream()
                    .sorted((a, b) -> b.getCreatedAt() != null && a.getCreatedAt() != null ? 
                             b.getCreatedAt().compareTo(a.getCreatedAt()) : 0)
                    .skip(page * size)
                    .limit(size)
                    .collect(java.util.stream.Collectors.toList());
            }
            
            return ResponseEntity.ok(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(true)
                    .message("Loan applications retrieved successfully")
                    .data(applications)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get all applications failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve applications")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Pending Loan Applications - Using existing getLoansByStatus
     * GET /api/loan/applications/pending
     */
    @GetMapping("/applications/pending")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getPendingApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) LoanType loanType,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateLoanOfficerSession(session);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<LoanResponse> loanPage = loanService.getLoansByStatus(LoanStatus.PENDING, pageable);
            
            List<LoanResponse> pendingApplications = loanPage.getContent();
            
            // Filter by loan type if specified
            if (loanType != null) {
                pendingApplications = pendingApplications.stream()
                    .filter(loan -> loan.getLoanType() == loanType)
                    .collect(java.util.stream.Collectors.toList());
            }
            
            return ResponseEntity.ok(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(true)
                    .message("Pending applications retrieved successfully")
                    .data(pendingApplications)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get pending applications failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve pending applications")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Loan Application Details - Using existing getLoanById
     * GET /api/loan-officer/applications/{loanId}
     */
    @GetMapping("/applications/{loanId}")
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanApplicationDetails(
            @PathVariable Long loanId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            LoanResponse loanDetails = loanService.getLoanById(loanId);
            
            if (loanDetails == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Log access using existing audit method
            auditLogService.createAuditLog(
                loanOfficer,
                "LOAN_APPLICATION_ACCESSED",
                "Loan application " + loanId + " accessed for review",
                httpRequest.getRemoteAddr()
            );
            
            return ResponseEntity.ok(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("Loan application details retrieved successfully")
                    .data(loanDetails)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loan application details failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("Failed to retrieve loan application details")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Approve Loan Application - Using existing approveLoan
     * POST /api/loan-officer/applications/{loanId}/approve
     */
    @PostMapping("/applications/{loanId}/approve")
    public ResponseEntity<ApiResponse<LoanResponse>> approveLoan(
            @PathVariable Long loanId,
            @RequestParam(required = false) String comments,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            log.info("Loan approval attempt by officer: {} for loan: {}", officerId, loanId);
            
            LoanResponse approvedLoan = loanService.approveLoan(loanId, loanOfficer, comments);
            
            return ResponseEntity.ok(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("Loan approved successfully")
                    .data(approvedLoan)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Loan approval failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("Loan approval failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Reject Loan Application - Using existing rejectLoan
     * POST /api/loan-officer/applications/{loanId}/reject
     */
    @PostMapping("/applications/{loanId}/reject")
    public ResponseEntity<ApiResponse<LoanResponse>> rejectLoan(
            @PathVariable Long loanId,
            @RequestParam String rejectionReason,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            log.info("Loan rejection by officer: {} for loan: {}", officerId, loanId);
            
            LoanResponse rejectedLoan = loanService.rejectLoan(loanId, rejectionReason, loanOfficer);
            
            return ResponseEntity.ok(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("Loan rejected successfully")
                    .data(rejectedLoan)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Loan rejection failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("Loan rejection failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update Loan Status - Using existing updateLoanStatus
     * PUT /api/loan-officer/applications/{loanId}/status
     */
    @PutMapping("/applications/{loanId}/status")
    public ResponseEntity<ApiResponse<LoanResponse>> updateLoanStatus(
            @PathVariable Long loanId,
            @RequestParam LoanStatus newStatus,
            @RequestParam(required = false) String reason,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            log.info("Loan status update by officer: {} for loan: {} to status: {}", officerId, loanId, newStatus);
            
            LoanResponse updatedLoan = loanService.updateLoanStatus(loanId, newStatus, reason, loanOfficer);
            
            return ResponseEntity.ok(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("Loan status updated successfully")
                    .data(updatedLoan)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Loan status update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("Failed to update loan status")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== KYC AND DOCUMENTATION ==========
    
    /**
     * Get Loan KYC Status - Using existing getKYCCompletionStatus
     * GET /api/loan-officer/applications/{loanId}/kyc-status
     */
    @GetMapping("/applications/{loanId}/kyc-status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLoanKYCStatus(
            @PathVariable Long loanId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateLoanOfficerSession(session);
            
            LoanResponse loan = loanService.getLoanById(loanId);
            if (loan == null) {
                return ResponseEntity.notFound().build();
            }
            
            User customer = userService.getUserEntityById(loan.getCustomerId());
            Map<String, Object> kycStatus = kycDocumentService.getKYCCompletionStatus(customer);
            
            // Add loan-specific information
            kycStatus.put("loanId", loanId);
            kycStatus.put("loanType", loan.getLoanType());
            kycStatus.put("principalAmount", loan.getPrincipalAmount());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("KYC status retrieved successfully")
                    .data(kycStatus)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loan KYC status failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve KYC status")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== LOAN PORTFOLIO MANAGEMENT ==========
    
    /**
     * Get Overdue Loans - Using existing getOverdueLoans
     * GET /api/loan-officer/overdue
     */
    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getOverdueLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateLoanOfficerSession(session);
            
            List<LoanResponse> overdueLoans = loanService.getOverdueLoans();
            
            // Simple pagination
            int start = page * size;
            int end = Math.min(start + size, overdueLoans.size());
            
            if (start < overdueLoans.size()) {
                overdueLoans = overdueLoans.subList(start, end);
            } else {
                overdueLoans = List.of();
            }
            
            return ResponseEntity.ok(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(true)
                    .message("Overdue loans retrieved successfully")
                    .data(overdueLoans)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get overdue loans failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve overdue loans")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== LOAN PRODUCT MANAGEMENT ==========
    
    /**
     * Get All Loan Products - Using existing methods
     * GET /api/loan-officer/products
     */
    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<LoanProductResponse>>> getLoanProducts(
            @RequestParam(required = false) LoanType loanType,
            @RequestParam(required = false) Boolean activeOnly,
            HttpServletRequest httpRequest) {
        try {
            // Removed session validation for easier testing
            
            List<LoanProductResponse> loanProducts;
            
            if (Boolean.TRUE.equals(activeOnly)) {
                loanProducts = loanProductService.getActiveLoanProducts();
            } else if (loanType != null) {
                loanProducts = loanProductService.getLoanProductsByType(loanType);
            } else {
                loanProducts = loanProductService.getAllLoanProducts();
            }
            
            return ResponseEntity.ok(
                ApiResponse.<List<LoanProductResponse>>builder()
                    .success(true)
                    .message("Loan products retrieved successfully")
                    .data(loanProducts)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loan products failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<LoanProductResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve loan products")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
        /**
     * Get Single Loan Product by ID
     * GET /api/loan/products/{productId}
     */
    @GetMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<LoanProductResponse>> getLoanProductById(
            @PathVariable Long productId,
            HttpServletRequest httpRequest) {
        try {
            // Removed session validation for easier testing
            
            LoanProductResponse loanProduct = loanProductService.getLoanProductById(productId);
            
            return ResponseEntity.ok(
                ApiResponse.<LoanProductResponse>builder()
                    .success(true)
                    .message("Loan product retrieved successfully")
                    .data(loanProduct)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loan product failed for ID {}: {}", productId, e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanProductResponse>builder()
                    .success(false)
                    .message("Failed to retrieve loan product")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Create Loan Product - Using existing createLoanProduct
     * POST /api/loan-officer/products
     */
    @PostMapping("/products")
    public ResponseEntity<ApiResponse<LoanProductResponse>> createLoanProduct(
            @Valid @RequestBody CreateLoanProductRequest request,
            HttpServletRequest httpRequest) {
        try {
            // Removed session validation - using null for createdBy
            log.info("Loan product creation without authentication");
            
            LoanProductResponse newProduct = loanProductService.createLoanProduct(request, null);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<LoanProductResponse>builder()
                    .success(true)
                    .message("Loan product created successfully")
                    .data(newProduct)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Loan product creation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanProductResponse>builder()
                    .success(false)
                    .message("Loan product creation failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update Loan Product - Using existing updateLoanProduct
     * PUT /api/loan-officer/products/{productId}
     */
    @PutMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<LoanProductResponse>> updateLoanProduct(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateLoanProductRequest request,
            HttpServletRequest httpRequest) {
        try {
            // Removed session validation - using null for updatedBy
            log.info("Loan product update without authentication for product: {}", productId);
            
            LoanProductResponse updatedProduct = loanProductService.updateLoanProduct(productId, request, null);
            
            return ResponseEntity.ok(
                ApiResponse.<LoanProductResponse>builder()
                    .success(true)
                    .message("Loan product updated successfully")
                    .data(updatedProduct)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Loan product update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanProductResponse>builder()
                    .success(false)
                    .message("Loan product update failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== LOAN DISBURSEMENT ==========
    
    /**
     * Disburse Approved Loan - Using existing disburseLoan
     * POST /api/loan-officer/loans/{loanId}/disburse
     */
    @PostMapping("/loans/{loanId}/disburse")
    public ResponseEntity<ApiResponse<LoanResponse>> disburseLoan(
            @PathVariable Long loanId,
            @RequestParam Long disbursementAccountId,
            @RequestParam(required = false) String disbursementNotes,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            log.info("Loan disbursement by officer: {} for loan: {}", officerId, loanId);
            
            LoanResponse disbursedLoan = loanService.disburseLoan(loanId, disbursementAccountId, loanOfficer);
            
            return ResponseEntity.ok(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("Loan disbursed successfully")
                    .data(disbursedLoan)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Loan disbursement failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("Loan disbursement failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Health check endpoint
     * GET /api/loan-officer/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Loan Officer service is healthy")
                .data("Loan management service is running")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
    
    /**
     * Delete Loan Product
     * DELETE /api/loan/products/{productId}
     */
    @DeleteMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<String>> deleteLoanProduct(
            @PathVariable Long productId,
            HttpServletRequest httpRequest) {
        try {
            // Removed session validation - using null for deletedBy
            log.info("Loan product deletion without authentication for product: {}", productId);
            
            // Check if product exists first
            LoanProductResponse existingProduct = loanProductService.getLoanProductById(productId);
            if (existingProduct == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Perform hard delete
            loanProductService.deleteLoanProduct(productId, null);
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("Loan product deleted successfully")
                    .data("Product ID: " + productId + " has been permanently deleted")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (SecurityException e) {
            log.error("Security error during loan product deletion: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Access denied")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        } catch (Exception e) {
            log.error("Loan product deletion failed: {}", e.getMessage());
            
            // Check if it's a foreign key constraint violation
            String errorMessage = e.getMessage();
            if (errorMessage != null && 
                (errorMessage.contains("foreign key constraint") || 
                 errorMessage.contains("Cannot delete or update a parent row"))) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Loan product deletion failed")
                        .errorDetails("Cannot delete this loan product because there are existing loans using it. " +
                                "Please deactivate the product instead or handle all associated loans first.")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Loan product deletion failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Validate loan officer session - Simple implementation
     */
    private Long validateLoanOfficerSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        if (userId == null || userRole == null) {
            throw new SecurityException("Authentication required");
        }
        
        if (userRole != UserRole.LOAN_MANAGER && userRole != UserRole.BANK_MANAGER) {
            throw new SecurityException("Loan Manager access only");
        }
        
        return userId;
    }
}