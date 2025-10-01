package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.LoanApplicationRequest;
import com.bank.online_web_bank.dto.response.LoanResponse;
import com.bank.online_web_bank.dto.response.LoanSummaryResponse;
import com.bank.online_web_bank.entity.Loan;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.LoanStatus;
import com.bank.online_web_bank.enums.LoanType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface LoanService {
    
    // ========== LOAN APPLICATION & CREATION ==========
    
    /**
     * Apply for a new loan
     */
    LoanResponse applyForLoan(LoanApplicationRequest request, User applicant);
    
    /**
     * Create a loan manually (for staff use)
     */
    LoanResponse createLoan(LoanApplicationRequest request, User customer, User createdBy);
    
    /**
     * Generate unique loan number
     */
    String generateLoanNumber(LoanType loanType);
    
    // ========== LOAN APPROVAL WORKFLOW ==========
    
    /**
     * Approve a loan application
     */
    LoanResponse approveLoan(Long loanId, User approvedBy, String comments);
    
    /**
     * Reject a loan application
     */
    LoanResponse rejectLoan(Long loanId, String rejectionReason, User rejectedBy);
    
    /**
     * Put loan on hold
     */
    LoanResponse holdLoan(Long loanId, String reason, User processedBy);
    
    /**
     * Get loans pending approval
     */
    List<LoanResponse> getPendingLoans();
    
    /**
     * Get loans by approval status with pagination
     */
    Page<LoanResponse> getLoansByStatus(LoanStatus status, Pageable pageable);
    
    // ========== LOAN DISBURSEMENT ==========
    
    /**
     * Disburse approved loan amount to customer account
     */
    LoanResponse disburseLoan(Long loanId, Long disbursementAccountId, User processedBy);
    
    /**
     * Get loans ready for disbursement
     */
    List<LoanResponse> getLoansReadyForDisbursement();
    
    // ========== LOAN RETRIEVAL ==========
    
    /**
     * Get loan by ID
     */
    LoanResponse getLoanById(Long loanId);
    
    /**
     * Get loan entity by ID (for internal use)
     */
    Loan getLoanEntityById(Long loanId);
    
    /**
     * Get loan by loan number
     */
    LoanResponse getLoanByNumber(String loanNumber);
    
    /**
     * Get customer loans
     */
    List<LoanResponse> getCustomerLoans(Long customerId);
    
    /**
     * Get customer loans with pagination
     */
    Page<LoanResponse> getCustomerLoans(Long customerId, Pageable pageable);
    
    /**
     * Get customer active loans
     */
    List<LoanResponse> getCustomerActiveLoans(Long customerId);
    
    /**
     * Get customer loan summary
     */
    List<LoanSummaryResponse> getCustomerLoanSummary(Long customerId);
    
    /**
     * Get customer loans by status
     */
    List<LoanResponse> getCustomerLoansByStatus(Long customerId, LoanStatus status);
    
    /**
     * Cancel loan application (for pending loans)
     */
    LoanResponse cancelLoanApplication(Long loanId, String reason, User cancelledBy);
    
    // ========== EMI MANAGEMENT ==========
    
    /**
     * Calculate EMI amount
     */
    BigDecimal calculateEMI(BigDecimal principalAmount, BigDecimal interestRate, int tenureMonths);
    
    /**
     * Calculate total interest
     */
    BigDecimal calculateTotalInterest(BigDecimal principalAmount, BigDecimal emiAmount, int tenureMonths);
    
    /**
     * Process EMI payment
     */
    LoanResponse processEMIPayment(Long loanId, BigDecimal paymentAmount, Long fromAccountId, User processedBy);
    
    /**
     * Get loans with upcoming EMI
     */
    List<LoanResponse> getLoansWithUpcomingEMI(LocalDate date);
    
    /**
     * Get overdue loans
     */
    List<LoanResponse> getOverdueLoans();
    
    /**
     * Calculate next EMI date
     */
    LocalDate calculateNextEMIDate(LocalDate disbursementDate, int paymentsMade);
    
    // ========== LOAN MANAGEMENT ==========
    
    /**
     * Update loan status
     */
    LoanResponse updateLoanStatus(Long loanId, LoanStatus newStatus, String reason, User updatedBy);
    
    /**
     * Close loan (full repayment)
     */
    LoanResponse closeLoan(Long loanId, String reason, User closedBy);
    
    /**
     * Prepay loan partially
     */
    LoanResponse prepayLoan(Long loanId, BigDecimal prepaymentAmount, Long fromAccountId, User processedBy);
    
    /**
     * Restructure loan terms
     */
    LoanResponse restructureLoan(Long loanId, BigDecimal newInterestRate, int newTenureMonths, 
                               String reason, User processedBy);
    
    // ========== LOAN SEARCH & FILTERING ==========
    
    /**
     * Search loans by various criteria
     */
    List<LoanResponse> searchLoans(String searchTerm);
    
    /**
     * Get loans by type
     */
    List<LoanResponse> getLoansByType(LoanType loanType);
    
    /**
     * Get loans by type and status
     */
    List<LoanResponse> getLoansByTypeAndStatus(LoanType loanType, LoanStatus status);
    
    /**
     * Get loans by amount range
     */
    List<LoanResponse> getLoansByAmountRange(Long customerId, BigDecimal minAmount, BigDecimal maxAmount);
    
    /**
     * Get loans by date range
     */
    List<LoanResponse> getLoansByDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get disbursed loans by date range
     */
    List<LoanResponse> getDisbursedLoansByDateRange(LocalDate startDate, LocalDate endDate);
    
    // ========== LOAN ELIGIBILITY & VALIDATION ==========
    
    /**
     * Check loan eligibility for customer
     */
    boolean checkLoanEligibility(Long customerId, LoanType loanType, BigDecimal requestedAmount);
    
    /**
     * Calculate maximum loan amount for customer
     */
    BigDecimal calculateMaximumLoanAmount(Long customerId, BigDecimal monthlyIncome);
    
    /**
     * Validate loan application
     */
    boolean validateLoanApplication(LoanApplicationRequest request, User customer);
    
    /**
     * Check if customer has existing active loans
     */
    boolean hasActiveLoan(Long customerId);
    
    /**
     * Get customer credit score (simplified)
     */
    int getCustomerCreditScore(Long customerId);
    
    // ========== LOAN ANALYTICS & REPORTING ==========
    
    /**
     * Get total active loan amount
     */
    BigDecimal getTotalActiveLoanAmount();
    
    /**
     * Get total outstanding amount
     */
    BigDecimal getTotalOutstandingAmount();
    
    /**
     * Count loans by status
     */
    Long countLoansByStatus(LoanStatus status);
    
    /**
     * Count active loans by type
     */
    Long countActiveLoansByType(LoanType loanType);
    
    /**
     * Get loan portfolio summary
     */
    Map<String, Object> getLoanPortfolioSummary();
    
    /**
     * Get monthly loan disbursement report
     */
    Map<String, Object> getMonthlyDisbursementReport(int year, int month);
    
    /**
     * Get loan collection report
     */
    Map<String, Object> getLoanCollectionReport(LocalDate startDate, LocalDate endDate);
    
    // ========== LOAN NOTIFICATIONS ==========
    
    /**
     * Send EMI reminder notifications
     */
    void sendEMIReminders();
    
    /**
     * Send overdue loan notifications
     */
    void sendOverdueNotifications();
    
    /**
     * Send loan approval notification
     */
    void sendLoanApprovalNotification(Long loanId);
    
    /**
     * Send loan disbursement notification
     */
    void sendLoanDisbursementNotification(Long loanId);
    
    // ========== MAINTENANCE & CLEANUP ==========
    
    /**
     * Update loan statuses (for scheduled jobs)
     */
    void updateLoanStatuses();
    
    /**
     * Calculate and apply penalties for overdue loans
     */
    void processOverduePenalties();
    
    /**
     * Generate loan statements
     */
    void generateLoanStatements(Long customerId, int year, int month);
    
    // ========== VALIDATION UTILITIES ==========
    
    /**
     * Validate loan number format
     */
    boolean isValidLoanNumber(String loanNumber);
    
    /**
     * Check if loan can be modified
     */
    boolean canModifyLoan(Long loanId, User user);
    
    /**
     * Check if loan can be disbursed
     */
    boolean canDisburseLoan(Long loanId);
    
    /**
     * Check if EMI can be processed
     */
    boolean canProcessEMI(Long loanId, BigDecimal amount);
}