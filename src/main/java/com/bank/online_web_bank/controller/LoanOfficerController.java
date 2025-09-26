package com.bank.online_web_bank.controller;

import com.bank.online_web_bank.dto.request.CreateLoanProductRequest;
import com.bank.online_web_bank.dto.request.UpdateLoanProductRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.LoanResponse;
import com.bank.online_web_bank.dto.response.LoanProductResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.dto.response.KYCDocumentResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.LoanStatus;
import com.bank.online_web_bank.enums.LoanType;
import com.bank.online_web_bank.enums.DocumentStatus;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * LoanOfficerController - University Level Loan Management Controller
 * Handles loan officer operations for loan processing and portfolio management
 * Industrial Grade Implementation for Sri Lankan Banking System
 * 
 * Security: Only LOAN_MANAGER role can access these endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/loan-officer")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('LOAN_MANAGER')")
public class LoanOfficerController {
    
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
     * Get Loan Officer Dashboard
     * GET /api/loan-officer/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLoanOfficerDashboard(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateLoanOfficerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            Map<String, Object> dashboardData = new HashMap<>();
            
            // Loan application statistics
            dashboardData.put("pendingApplications", loanService.countLoansByStatus(LoanStatus.PENDING));
            dashboardData.put("underReview", loanService.countLoansByStatus(LoanStatus.UNDER_REVIEW));
            dashboardData.put("approvedToday", getTodaysApprovedLoans(currentUser));
            dashboardData.put("rejectedToday", getTodaysRejectedLoans(currentUser));
            
            // Portfolio metrics
            dashboardData.put("activeLoans", loanService.countLoansByStatus(LoanStatus.ACTIVE));
            dashboardData.put("totalPortfolioValue", loanService.getTotalPortfolioValue());
            dashboardData.put("overdueLoans", loanService.getOverdueLoansCount());
            dashboardData.put("defaultedLoans", loanService.countLoansByStatus(LoanStatus.DEFAULTED));
            
            // Officer performance metrics
            dashboardData.put("loansProcessedThisMonth", getMonthlyProcessedLoans(currentUser));
            dashboardData.put("averageProcessingTime", getAverageProcessingTime(currentUser));
            dashboardData.put("approvalRate", getApprovalRate(currentUser));
            
            // Urgent items
            dashboardData.put("highValueApplications", getHighValuePendingApplications());
            dashboardData.put("longPendingApplications", getLongPendingApplications());
            dashboardData.put("kycPendingLoans", getKYCPendingLoans());
            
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
     * Get Pending Loan Applications
     * GET /api/loan-officer/applications/pending
     */
    @GetMapping("/applications/pending")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getPendingApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) LoanType loanType,
            @RequestParam(required = false) String sortBy,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateLoanOfficerSession(session);
            
            Pageable pageable = PageRequest.of(page, size);
            List<LoanResponse> pendingApplications;
            
            if (loanType != null) {
                pendingApplications = loanService.getPendingLoansByType(loanType, pageable);
            } else {
                pendingApplications = loanService.getPendingLoansForReview(pageable);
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
     * Get Loan Application Details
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
            
            // Log loan access for audit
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
     * Approve Loan Application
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
     * Reject Loan Application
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
     * Put Loan Under Review
     * POST /api/loan-officer/applications/{loanId}/review
     */
    @PostMapping("/applications/{loanId}/review")
    public ResponseEntity<ApiResponse<LoanResponse>> putLoanUnderReview(
            @PathVariable Long loanId,
            @RequestParam(required = false) String reviewComments,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            log.info("Loan put under review by officer: {} for loan: {}", officerId, loanId);
            
            LoanResponse reviewedLoan = loanService.putLoanUnderReview(loanId, reviewComments, loanOfficer);
            
            return ResponseEntity.ok(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("Loan put under review successfully")
                    .data(reviewedLoan)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Put loan under review failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("Failed to put loan under review")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== KYC AND DOCUMENTATION ==========
    
    /**
     * Get Loan KYC Status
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
            
            // Add loan-specific KYC requirements
            kycStatus.put("loanId", loanId);
            kycStatus.put("loanType", loan.getLoanType());
            kycStatus.put("requiresIncomeProof", isIncomeProofRequired(loan));
            kycStatus.put("requiresCollateralDocuments", isCollateralDocRequired(loan));
            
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
    
    /**
     * Request Additional Documents
     * POST /api/loan-officer/applications/{loanId}/request-documents
     */
    @PostMapping("/applications/{loanId}/request-documents")
    public ResponseEntity<ApiResponse<String>> requestAdditionalDocuments(
            @PathVariable Long loanId,
            @RequestParam List<String> documentTypes,
            @RequestParam String requestMessage,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            log.info("Additional documents requested by officer: {} for loan: {}", officerId, loanId);
            
            LoanResponse loan = loanService.getLoanById(loanId);
            User customer = userService.getUserEntityById(loan.getCustomerId());
            
            // Send document request to customer
            String result = loanService.requestAdditionalDocuments(loanId, documentTypes, requestMessage, loanOfficer);
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("Document request sent successfully")
                    .data(result)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Request additional documents failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Failed to request additional documents")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== LOAN PORTFOLIO MANAGEMENT ==========
    
    /**
     * Get Loan Portfolio Overview
     * GET /api/loan-officer/portfolio
     */
    @GetMapping("/portfolio")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLoanPortfolio(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateLoanOfficerSession(session);
            
            Map<String, Object> portfolioData = new HashMap<>();
            
            // Portfolio statistics
            portfolioData.put("totalActiveLoans", loanService.countLoansByStatus(LoanStatus.ACTIVE));
            portfolioData.put("totalPortfolioValue", loanService.getTotalPortfolioValue());
            portfolioData.put("averageLoanAmount", loanService.getAverageLoanAmount());
            
            // Performance metrics
            portfolioData.put("collectionEfficiency", getCollectionEfficiency());
            portfolioData.put("npaPercentage", getNPAPercentage());
            portfolioData.put("portfolioYield", getPortfolioYield());
            
            // Loan type breakdown
            portfolioData.put("loanTypeDistribution", getLoanTypeDistribution());
            portfolioData.put("tenureDistribution", getTenureDistribution());
            portfolioData.put("interestRateDistribution", getInterestRateDistribution());
            
            // Risk analysis
            portfolioData.put("riskGradeDistribution", getRiskGradeDistribution());
            portfolioData.put("overdueAnalysis", getOverdueAnalysis());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Loan portfolio retrieved successfully")
                    .data(portfolioData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loan portfolio failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve loan portfolio")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Overdue Loans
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
            
            Pageable pageable = PageRequest.of(page, size);
            List<LoanResponse> overdueLoans = loanService.getOverdueLoans(pageable);
            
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
     * Get All Loan Products
     * GET /api/loan-officer/products
     */
    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<LoanProductResponse>>> getLoanProducts(
            @RequestParam(required = false) LoanType loanType,
            @RequestParam(required = false) Boolean activeOnly,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateLoanOfficerSession(session);
            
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
     * Create Loan Product
     * POST /api/loan-officer/products
     */
    @PostMapping("/products")
    public ResponseEntity<ApiResponse<LoanProductResponse>> createLoanProduct(
            @Valid @RequestBody CreateLoanProductRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            log.info("Loan product creation by officer: {}", officerId);
            
            LoanProductResponse newProduct = loanProductService.createLoanProduct(request, loanOfficer);
            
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
     * Update Loan Product
     * PUT /api/loan-officer/products/{productId}
     */
    @PutMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<LoanProductResponse>> updateLoanProduct(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateLoanProductRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            log.info("Loan product update by officer: {} for product: {}", officerId, productId);
            
            LoanProductResponse updatedProduct = loanProductService.updateLoanProduct(productId, request, loanOfficer);
            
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
     * Disburse Approved Loan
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
            
            LoanResponse disbursedLoan = loanService.disburseLoan(loanId, disbursementAccountId, disbursementNotes, loanOfficer);
            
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
    
    // ========== REPORTING & ANALYTICS ==========
    
    /**
     * Get Loan Officer Performance Report
     * GET /api/loan-officer/reports/performance
     */
    @GetMapping("/reports/performance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPerformanceReport(
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long officerId = validateLoanOfficerSession(session);
            User loanOfficer = userService.getUserEntityById(officerId);
            
            Map<String, Object> performanceReport = loanService.getLoanOfficerPerformanceReport(loanOfficer, startDate, endDate);
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Performance report generated successfully")
                    .data(performanceReport)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Performance report generation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to generate performance report")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate loan officer session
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
    
    // Helper methods (simplified implementations for university level)
    private long getTodaysApprovedLoans(User officer) {
        return 5L; // Simplified for demo
    }
    
    private long getTodaysRejectedLoans(User officer) {
        return 2L; // Simplified for demo
    }
    
    private long getMonthlyProcessedLoans(User officer) {
        return 45L; // Simplified for demo
    }
    
    private String getAverageProcessingTime(User officer) {
        return "2.3 days"; // Simplified for demo
    }
    
    private String getApprovalRate(User officer) {
        return "78%"; // Simplified for demo
    }
    
    private long getHighValuePendingApplications() {
        return 3L; // Simplified for demo
    }
    
    private long getLongPendingApplications() {
        return 7L; // Simplified for demo
    }
    
    private long getKYCPendingLoans() {
        return 4L; // Simplified for demo
    }
    
    private boolean isIncomeProofRequired(LoanResponse loan) {
        return loan.getPrincipalAmount().compareTo(new BigDecimal("500000")) > 0;
    }
    
    private boolean isCollateralDocRequired(LoanResponse loan) {
        return loan.getLoanType() == LoanType.HOME_LOAN || loan.getLoanType() == LoanType.CAR_LOAN;
    }
    
    private String getCollectionEfficiency() {
        return "92.5%"; // Simplified for demo
    }
    
    private String getNPAPercentage() {
        return "3.2%"; // Simplified for demo
    }
    
    private String getPortfolioYield() {
        return "11.8%"; // Simplified for demo
    }
    
    private Map<String, Object> getLoanTypeDistribution() {
        Map<String, Object> distribution = new HashMap<>();
        distribution.put("HOME_LOAN", 45);
        distribution.put("PERSONAL_LOAN", 30);
        distribution.put("CAR_LOAN", 15);
        distribution.put("BUSINESS_LOAN", 10);
        return distribution;
    }
    
    private Map<String, Object> getTenureDistribution() {
        Map<String, Object> distribution = new HashMap<>();
        distribution.put("0-2 years", 20);
        distribution.put("2-5 years", 35);
        distribution.put("5-10 years", 30);
        distribution.put("10+ years", 15);
        return distribution;
    }
    
    private Map<String, Object> getInterestRateDistribution() {
        Map<String, Object> distribution = new HashMap<>();
        distribution.put("6-8%", 25);
        distribution.put("8-10%", 40);
        distribution.put("10-12%", 25);
        distribution.put("12%+", 10);
        return distribution;
    }
    
    private Map<String, Object> getRiskGradeDistribution() {
        Map<String, Object> distribution = new HashMap<>();
        distribution.put("Low Risk", 60);
        distribution.put("Medium Risk", 30);
        distribution.put("High Risk", 10);
        return distribution;
    }
    
    private Map<String, Object> getOverdueAnalysis() {
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("0-30 days", 15);
        analysis.put("30-60 days", 8);
        analysis.put("60-90 days", 4);
        analysis.put("90+ days", 2);
        return analysis;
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
}
