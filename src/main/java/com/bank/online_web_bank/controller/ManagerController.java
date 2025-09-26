package com.bank.online_web_bank.controller;

import com.bank.online_web_bank.dto.request.UserRegistrationRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.dto.response.TransactionResponse;
import com.bank.online_web_bank.dto.response.LoanResponse;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.dto.response.KYCDocumentResponse;
import com.bank.online_web_bank.dto.response.SupportTicketResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;
import com.bank.online_web_bank.enums.LoanStatus;
import com.bank.online_web_bank.enums.TransactionStatus;
import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.TicketStatus;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.service.AccountService;
import com.bank.online_web_bank.service.TransactionService;
import com.bank.online_web_bank.service.LoanService;
import com.bank.online_web_bank.service.KYCDocumentService;
import com.bank.online_web_bank.service.SupportTicketService;
import com.bank.online_web_bank.service.ReportService;
import com.bank.online_web_bank.service.AuditLogService;
import com.bank.online_web_bank.service.SystemConfigService;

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
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * ManagerController - University Level Bank Management Controller
 * Handles executive-level banking operations and oversight
 * Industrial Grade Implementation for Sri Lankan Banking System
 * 
 * Security: Only BANK_MANAGER role can access these endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/manager")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('BANK_MANAGER')")
public class ManagerController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private LoanService loanService;
    
    @Autowired
    private KYCDocumentService kycDocumentService;
    
    @Autowired
    private SupportTicketService supportTicketService;
    
    @Autowired
    private ReportService reportService;
    
    @Autowired
    private AuditLogService auditLogService;
    
    @Autowired
    private SystemConfigService systemConfigService;
    
    // ========== EXECUTIVE DASHBOARD ==========
    
    /**
     * Get Manager Dashboard - Executive Overview
     * GET /api/manager/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getManagerDashboard(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long managerId = validateManagerSession(session);
            User currentManager = userService.getUserEntityById(managerId);
            
            Map<String, Object> dashboardData = new HashMap<>();
            
            // Business metrics
            dashboardData.put("totalCustomers", userService.getTotalCustomers());
            dashboardData.put("totalAccounts", getTotalAccounts());
            dashboardData.put("totalBalance", getTotalCustomerBalance());
            dashboardData.put("activeLoans", loanService.countLoansByStatus(LoanStatus.ACTIVE));
            
            // Today's business summary
            LocalDate today = LocalDate.now();
            dashboardData.put("todayNewCustomers", getTodayNewCustomers(today));
            dashboardData.put("todayTransactions", getTodayTransactionCount(today));
            dashboardData.put("todayTransactionVolume", getTodayTransactionVolume(today));
            dashboardData.put("todayLoanApplications", getTodayLoanApplications(today));
            
            // Portfolio performance
            dashboardData.put("totalLoanPortfolio", loanService.getTotalPortfolioValue());
            dashboardData.put("overdueLoans", loanService.getOverdueLoansCount());
            dashboardData.put("npaPercentage", getNPAPercentage());
            dashboardData.put("collectionEfficiency", getCollectionEfficiency());
            
            // Operational metrics
            dashboardData.put("totalStaff", userService.getTotalStaff());
            dashboardData.put("pendingKYCDocuments", getPendingKYCCount());
            dashboardData.put("openSupportTickets", getOpenSupportTicketsCount());
            dashboardData.put("highPriorityIssues", getHighPriorityIssuesCount());
            
            // Compliance and risk
            dashboardData.put("kycComplianceRate", getKYCComplianceRate());
            dashboardData.put("suspiciousTransactions", getSuspiciousTransactionCount());
            dashboardData.put("systemHealthStatus", getSystemHealthStatus());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Manager dashboard retrieved successfully")
                    .data(dashboardData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get manager dashboard failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve manager dashboard")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== STAFF MANAGEMENT ==========
    
    /**
     * Create Staff Account
     * POST /api/manager/staff
     */
    @PostMapping("/staff")
    public ResponseEntity<ApiResponse<UserResponse>> createStaffAccount(
            @Valid @RequestBody UserRegistrationRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long managerId = validateManagerSession(session);
            User manager = userService.getUserEntityById(managerId);
            
            // Validate staff role
            if (request.getRole() == null || request.getRole() == UserRole.CUSTOMER) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<UserResponse>builder()
                        .success(false)
                        .message("Invalid staff role specified")
                        .errorDetails("Staff role must be specified and cannot be CUSTOMER")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            log.info("Staff account creation by manager: {} for role: {}", managerId, request.getRole());
            
            UserResponse newStaff = userService.createStaffUser(request, manager);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("Staff account created successfully")
                    .data(newStaff)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Staff account creation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Staff account creation failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get All Staff Members
     * GET /api/manager/staff
     */
    @GetMapping("/staff")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllStaff(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) UserStatus status,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            List<UserResponse> staff;
            
            if (role != null && status != null) {
                staff = userService.getUsersByRoleAndStatus(role, status);
            } else if (role != null) {
                staff = userService.getUsersByRole(role);
            } else if (status != null) {
                staff = userService.getUsersByStatus(status);
            } else {
                staff = userService.getAllStaff();
            }
            
            return ResponseEntity.ok(
                ApiResponse.<List<UserResponse>>builder()
                    .success(true)
                    .message("Staff list retrieved successfully")
                    .data(staff)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get staff list failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<UserResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve staff list")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Staff Performance Metrics
     * GET /api/manager/staff/{userId}/performance
     */
    @GetMapping("/staff/{userId}/performance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStaffPerformance(
            @PathVariable Long userId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            User staffMember = userService.getUserEntityById(userId);
            if (!staffMember.isStaff()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("User is not a staff member")
                        .errorDetails("Performance metrics only available for staff members")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            Map<String, Object> performanceData = generateStaffPerformanceMetrics(
                staffMember, startDate, endDate);
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Staff performance metrics retrieved successfully")
                    .data(performanceData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get staff performance failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve staff performance")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== KYC MANAGEMENT ==========
    
    /**
     * Get KYC Compliance Report
     * GET /api/manager/kyc/compliance-report
     */
    @GetMapping("/kyc/compliance-report")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getKYCComplianceReport(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            if (startDate == null) startDate = LocalDate.now().minusMonths(1);
            if (endDate == null) endDate = LocalDate.now();
            
            Map<String, Object> complianceReport = kycDocumentService.generateComplianceReport(startDate, endDate);
            
            // Add manager-level insights
            complianceReport.put("overallCompliance", getOverallKYCComplianceStatus());
            complianceReport.put("riskProfile", getCustomerRiskProfile());
            complianceReport.put("regulatoryStatus", getRegulatoryComplianceStatus());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("KYC compliance report generated successfully")
                    .data(complianceReport)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("KYC compliance report generation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to generate KYC compliance report")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Bulk Approve KYC Documents
     * POST /api/manager/kyc/bulk-approve
     */
    @PostMapping("/kyc/bulk-approve")
    public ResponseEntity<ApiResponse<String>> bulkApproveKYCDocuments(
            @RequestParam List<Long> documentIds,
            @RequestParam String approvalComments,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long managerId = validateManagerSession(session);
            User manager = userService.getUserEntityById(managerId);
            
            log.info("Bulk KYC approval by manager: {} for {} documents", managerId, documentIds.size());
            
            List<KYCDocumentResponse> approvedDocs = kycDocumentService.bulkVerifyDocuments(
                documentIds, manager, approvalComments);
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("KYC documents bulk approved successfully")
                    .data(approvedDocs.size() + " documents approved")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Bulk KYC approval failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Bulk KYC approval failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Pending KYC Documents
     * GET /api/manager/kyc/pending
     */
    @GetMapping("/kyc/pending")
    public ResponseEntity<ApiResponse<List<KYCDocumentResponse>>> getPendingKYCDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<KYCDocumentResponse> pendingDocs = kycDocumentService.getDocumentsByStatus(
                DocumentStatus.PENDING_VERIFICATION, pageable);
            
            return ResponseEntity.ok(
                ApiResponse.<List<KYCDocumentResponse>>builder()
                    .success(true)
                    .message("Pending KYC documents retrieved successfully")
                    .data(pendingDocs.getContent())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get pending KYC documents failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<KYCDocumentResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve pending KYC documents")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== FINANCIAL REPORTS ==========
    
    /**
     * Get Financial Reports Summary
     * GET /api/manager/reports/financial
     */
    @GetMapping("/reports/financial")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFinancialReports(
            @RequestParam(required = false) String reportType,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            if (startDate == null) startDate = LocalDate.now().minusMonths(1);
            if (endDate == null) endDate = LocalDate.now();
            
            Map<String, Object> financialReport = new HashMap<>();
            
            switch (reportType != null ? reportType.toLowerCase() : "summary") {
                case "profit_loss":
                    financialReport = reportService.generateProfitAndLossReport(startDate, endDate);
                    break;
                case "balance_sheet":
                    financialReport = reportService.generateBalanceSheetReport(endDate);
                    break;
                case "cash_flow":
                    financialReport = reportService.generateCashFlowStatement(startDate, endDate);
                    break;
                default:
                    // Summary report with key metrics
                    financialReport.put("profitLoss", reportService.generateProfitAndLossReport(startDate, endDate));
                    financialReport.put("balanceSheet", reportService.generateBalanceSheetReport(endDate));
                    financialReport.put("transactionVolume", getTotalTransactionVolume(startDate, endDate));
                    financialReport.put("loanPortfolio", getLoanPortfolioSummary());
                    break;
            }
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Financial report generated successfully")
                    .data(financialReport)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Financial report generation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to generate financial report")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Transaction Analysis Report
     * GET /api/manager/reports/transaction-analysis
     */
    @GetMapping("/reports/transaction-analysis")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTransactionAnalysis(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            if (startDate == null) startDate = LocalDate.now().minusMonths(1);
            if (endDate == null) endDate = LocalDate.now();
            
            Map<String, Object> transactionAnalysis = reportService.generateTransactionAnalysisReport(startDate, endDate);
            
            // Add manager-specific insights
            transactionAnalysis.put("riskAnalysis", getTransactionRiskAnalysis(startDate, endDate));
            transactionAnalysis.put("channelPerformance", getChannelPerformanceMetrics(startDate, endDate));
            transactionAnalysis.put("fraudDetection", getFraudDetectionSummary(startDate, endDate));
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Transaction analysis report generated successfully")
                    .data(transactionAnalysis)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Transaction analysis failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to generate transaction analysis")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== RISK MANAGEMENT ==========
    
    /**
     * Get High Value Transactions
     * GET /api/manager/risk/high-value-transactions
     */
    @GetMapping("/risk/high-value-transactions")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getHighValueTransactions(
            @RequestParam(defaultValue = "100000") BigDecimal threshold,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            List<TransactionResponse> highValueTransactions = transactionService.getHighValueTransactions(threshold);
            
            // Apply pagination
            int start = page * size;
            int end = Math.min(start + size, highValueTransactions.size());
            List<TransactionResponse> paginatedTransactions = highValueTransactions.subList(start, end);
            
            return ResponseEntity.ok(
                ApiResponse.<List<TransactionResponse>>builder()
                    .success(true)
                    .message("High value transactions retrieved successfully")
                    .data(paginatedTransactions)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get high value transactions failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<TransactionResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve high value transactions")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Risk Assessment Summary
     * GET /api/manager/risk/assessment
     */
    @GetMapping("/risk/assessment")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRiskAssessment(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            Map<String, Object> riskAssessment = new HashMap<>();
            
            // Credit risk
            riskAssessment.put("creditRisk", reportService.generateCreditRiskAssessment());
            
            // Operational risk
            riskAssessment.put("operationalRisk", reportService.generateOperationalRiskReport(
                LocalDate.now().minusMonths(1), LocalDate.now()));
            
            // Liquidity risk
            riskAssessment.put("liquidityRisk", reportService.generateLiquidityRiskReport());
            
            // Fraud risk
            riskAssessment.put("fraudRisk", reportService.generateFraudDetectionReport(
                LocalDate.now().minusMonths(1), LocalDate.now()));
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Risk assessment completed successfully")
                    .data(riskAssessment)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Risk assessment failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Risk assessment failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== LOAN PORTFOLIO MANAGEMENT ==========
    
    /**
     * Get Loan Portfolio Overview
     * GET /api/manager/loans/portfolio
     */
    @GetMapping("/loans/portfolio")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLoanPortfolioOverview(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            Map<String, Object> portfolioData = new HashMap<>();
            
            // Portfolio summary
            portfolioData.put("totalPortfolioValue", loanService.getTotalPortfolioValue());
            portfolioData.put("totalActiveLoans", loanService.countLoansByStatus(LoanStatus.ACTIVE));
            portfolioData.put("averageLoanAmount", loanService.getAverageLoanAmount());
            
            // Risk metrics
            portfolioData.put("overdueLoans", loanService.getOverdueLoansCount());
            portfolioData.put("npaPercentage", getNPAPercentage());
            portfolioData.put("provisionCoverage", getProvisionCoverage());
            
            // Performance metrics
            portfolioData.put("collectionEfficiency", getCollectionEfficiency());
            portfolioData.put("portfolioYield", getPortfolioYield());
            portfolioData.put("growthRate", getPortfolioGrowthRate());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Loan portfolio overview retrieved successfully")
                    .data(portfolioData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loan portfolio overview failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve loan portfolio overview")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Approve High Value Loan
     * POST /api/manager/loans/{loanId}/approve
     */
    @PostMapping("/loans/{loanId}/approve")
    public ResponseEntity<ApiResponse<LoanResponse>> approveHighValueLoan(
            @PathVariable Long loanId,
            @RequestParam(required = false) String approvalComments,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long managerId = validateManagerSession(session);
            User manager = userService.getUserEntityById(managerId);
            
            log.info("High value loan approval by manager: {} for loan: {}", managerId, loanId);
            
            LoanResponse approvedLoan = loanService.approveLoan(loanId, manager, approvalComments);
            
            return ResponseEntity.ok(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("High value loan approved successfully")
                    .data(approvedLoan)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("High value loan approval failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("High value loan approval failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== SUPPORT AND OPERATIONS ==========
    
    /**
     * Get Support Tickets Overview
     * GET /api/manager/support/overview
     */
    @GetMapping("/support/overview")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSupportOverview(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            Map<String, Object> supportOverview = supportTicketService.getTicketStatistics();
            
            // Add management insights
            supportOverview.put("staffPerformance", getSupportStaffPerformance());
            supportOverview.put("customerSatisfaction", supportTicketService.getCustomerSatisfactionMetrics());
            supportOverview.put("resolutionTrends", getResolutionTrendAnalysis());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Support overview retrieved successfully")
                    .data(supportOverview)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get support overview failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve support overview")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== SYSTEM OVERSIGHT ==========
    
    /**
     * Get System Status and Health
     * GET /api/manager/system/status
     */
    @GetMapping("/system/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemStatus(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateManagerSession(session);
            
            Map<String, Object> systemStatus = systemConfigService.getSystemStatus();
            
            // Add operational metrics
            systemStatus.put("userActivity", getUserActivityMetrics());
            systemStatus.put("transactionMetrics", getTransactionMetrics());
            systemStatus.put("systemPerformance", getSystemPerformanceMetrics());
            systemStatus.put("securityStatus", getSecurityStatusMetrics());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("System status retrieved successfully")
                    .data(systemStatus)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get system status failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve system status")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate manager session
     */
    private Long validateManagerSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        if (userId == null || userRole == null) {
            throw new SecurityException("Authentication required");
        }
        
        if (userRole != UserRole.BANK_MANAGER) {
            throw new SecurityException("Bank Manager access only");
        }
        
        return userId;
    }
    
    // Helper methods for dashboard metrics (simplified for university level)
    private long getTotalAccounts() {
        return 1250L; // Simplified implementation
    }
    
    private BigDecimal getTotalCustomerBalance() {
        return new BigDecimal("45000000.00"); // 45M LKR
    }
    
    private long getTodayNewCustomers(LocalDate date) {
        return 12L;
    }
    
    private long getTodayTransactionCount(LocalDate date) {
        return 456L;
    }
    
    private BigDecimal getTodayTransactionVolume(LocalDate date) {
        return new BigDecimal("2500000.00"); // 2.5M LKR
    }
    
    private long getTodayLoanApplications(LocalDate date) {
        return 8L;
    }
    
    private String getNPAPercentage() {
        return "2.8%"; // Non-Performing Assets
    }
    
    private String getCollectionEfficiency() {
        return "94.2%";
    }
    
    private long getPendingKYCCount() {
        return 23L;
    }
    
    private long getOpenSupportTicketsCount() {
        return 15L;
    }
    
    private long getHighPriorityIssuesCount() {
        return 3L;
    }
    
    private String getKYCComplianceRate() {
        return "89.5%";
    }
    
    private long getSuspiciousTransactionCount() {
        return 2L;
    }
    
    private String getSystemHealthStatus() {
        return "Healthy";
    }
    
    private Map<String, Object> generateStaffPerformanceMetrics(User staff, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("transactionsProcessed", 145);
        metrics.put("customerSatisfactionRating", 4.3);
        metrics.put("averageProcessingTime", "3.2 minutes");
        metrics.put("errorRate", "0.8%");
        return metrics;
    }
    
    private Map<String, Object> getOverallKYCComplianceStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("compliantCustomers", 892);
        status.put("nonCompliantCustomers", 45);
        status.put("complianceRate", "95.2%");
        return status;
    }
    
    private Map<String, Object> getCustomerRiskProfile() {
        Map<String, Object> profile = new HashMap<>();
        profile.put("lowRisk", 750);
        profile.put("mediumRisk", 180);
        profile.put("highRisk", 25);
        return profile;
    }
    
    private String getRegulatoryComplianceStatus() {
        return "Compliant";
    }
    
    private BigDecimal getTotalTransactionVolume(LocalDate startDate, LocalDate endDate) {
        return new BigDecimal("75000000.00"); // 75M LKR for the period
    }
    
    private Map<String, Object> getLoanPortfolioSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalValue", new BigDecimal("25000000.00"));
        summary.put("activeLoans", 234);
        summary.put("averageAmount", new BigDecimal("106837.60"));
        return summary;
    }
    
    private Map<String, Object> getTransactionRiskAnalysis(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("riskScore", "Low");
        analysis.put("suspiciousTransactions", 3);
        analysis.put("flaggedPatterns", 1);
        return analysis;
    }
    
    private Map<String, Object> getChannelPerformanceMetrics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("onlineTransactions", 1250);
        metrics.put("branchTransactions", 456);
        metrics.put("atmTransactions", 890);
        return metrics;
    }
    
    private Map<String, Object> getFraudDetectionSummary(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> summary = new HashMap<>();
        summary.put("detectedFraud", 2);
        summary.put("preventedLoss", new BigDecimal("125000.00"));
        summary.put("falsePositives", 5);
        return summary;
    }
    
    private String getProvisionCoverage() {
        return "12.5%";
    }
    
    private String getPortfolioYield() {
        return "11.8%";
    }
    
    private String getPortfolioGrowthRate() {
        return "15.3%";
    }
    
    private Map<String, Object> getSupportStaffPerformance() {
        Map<String, Object> performance = new HashMap<>();
        performance.put("averageResolutionTime", "4.2 hours");
        performance.put("firstCallResolution", "78%");
        performance.put("ticketBacklog", 15);
        return performance;
    }
    
    private Map<String, Object> getResolutionTrendAnalysis() {
        Map<String, Object> trends = new HashMap<>();
        trends.put("thisMonth", 145);
        trends.put("lastMonth", 132);
        trends.put("improvement", "9.8%");
        return trends;
    }
    
    private Map<String, Object> getUserActivityMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("activeUsers", 1205);
        metrics.put("sessionsToday", 2345);
        metrics.put("avgSessionDuration", "12.5 minutes");
        return metrics;
    }
    
    private Map<String, Object> getTransactionMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("successRate", "98.7%");
        metrics.put("averageProcessingTime", "2.1 seconds");
        metrics.put("peakThroughput", "450 TPS");
        return metrics;
    }
    
    private Map<String, Object> getSystemPerformanceMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("uptime", "99.9%");
        metrics.put("responseTime", "120ms");
        metrics.put("errorRate", "0.1%");
        return metrics;
    }
    
    private Map<String, Object> getSecurityStatusMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("securityIncidents", 0);
        metrics.put("lastSecurityUpdate", "2024-12-10");
        metrics.put("vulnerabilities", 0);
        return metrics;
    }
    
    /**
     * Health check endpoint
     * GET /api/manager/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Manager service is healthy")
                .data("Bank management service is running")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
}
