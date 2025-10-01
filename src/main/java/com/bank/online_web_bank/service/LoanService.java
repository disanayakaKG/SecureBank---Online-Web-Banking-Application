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

    LoanResponse applyForLoan(LoanApplicationRequest request, User applicant);

    LoanResponse createLoan(LoanApplicationRequest request, User customer, User createdBy);
    
    String generateLoanNumber(LoanType loanType);
    
    // ========== LOAN APPROVAL WORKFLOW ==========

    LoanResponse approveLoan(Long loanId, User approvedBy, String comments);
    
    LoanResponse rejectLoan(Long loanId, String rejectionReason, User rejectedBy);

    LoanResponse holdLoan(Long loanId, String reason, User processedBy);
    
    List<LoanResponse> getPendingLoans();

    Page<LoanResponse> getLoansByStatus(LoanStatus status, Pageable pageable);
    
    // ========== LOAN DISBURSEMENT ==========
    
    LoanResponse disburseLoan(Long loanId, Long disbursementAccountId, User processedBy);

    List<LoanResponse> getLoansReadyForDisbursement();
    
    // ========== LOAN RETRIEVAL ==========

    LoanResponse getLoanById(Long loanId);

    Loan getLoanEntityById(Long loanId);

    LoanResponse getLoanByNumber(String loanNumber);

    List<LoanResponse> getCustomerLoans(Long customerId);

    Page<LoanResponse> getCustomerLoans(Long customerId, Pageable pageable);

    List<LoanResponse> getCustomerActiveLoans(Long customerId);

    List<LoanSummaryResponse> getCustomerLoanSummary(Long customerId);

    List<LoanResponse> getCustomerLoansByStatus(Long customerId, LoanStatus status);
  
    LoanResponse cancelLoanApplication(Long loanId, String reason, User cancelledBy);
    
    // ========== EMI MANAGEMENT ==========

    BigDecimal calculateEMI(BigDecimal principalAmount, BigDecimal interestRate, int tenureMonths);

    BigDecimal calculateTotalInterest(BigDecimal principalAmount, BigDecimal emiAmount, int tenureMonths);

    LoanResponse processEMIPayment(Long loanId, BigDecimal paymentAmount, Long fromAccountId, User processedBy);

    List<LoanResponse> getLoansWithUpcomingEMI(LocalDate date);

    List<LoanResponse> getOverdueLoans();

    LocalDate calculateNextEMIDate(LocalDate disbursementDate, int paymentsMade);
    
    // ========== LOAN MANAGEMENT ==========

    LoanResponse updateLoanStatus(Long loanId, LoanStatus newStatus, String reason, User updatedBy);

    LoanResponse closeLoan(Long loanId, String reason, User closedBy);

    LoanResponse prepayLoan(Long loanId, BigDecimal prepaymentAmount, Long fromAccountId, User processedBy);

    LoanResponse restructureLoan(Long loanId, BigDecimal newInterestRate, int newTenureMonths, 
                               String reason, User processedBy);
    
    // ========== LOAN SEARCH & FILTERING ==========

    List<LoanResponse> searchLoans(String searchTerm);
    
    List<LoanResponse> getLoansByType(LoanType loanType);

    List<LoanResponse> getLoansByTypeAndStatus(LoanType loanType, LoanStatus status);

    List<LoanResponse> getLoansByAmountRange(Long customerId, BigDecimal minAmount, BigDecimal maxAmount);

    List<LoanResponse> getLoansByDateRange(LocalDate startDate, LocalDate endDate);

    List<LoanResponse> getDisbursedLoansByDateRange(LocalDate startDate, LocalDate endDate);
    
    // ========== LOAN ELIGIBILITY & VALIDATION ==========

    boolean checkLoanEligibility(Long customerId, LoanType loanType, BigDecimal requestedAmount);

    BigDecimal calculateMaximumLoanAmount(Long customerId, BigDecimal monthlyIncome);

    boolean validateLoanApplication(LoanApplicationRequest request, User customer);

    boolean hasActiveLoan(Long customerId);

    int getCustomerCreditScore(Long customerId);
    
    // ========== LOAN ANALYTICS & REPORTING ==========

    BigDecimal getTotalActiveLoanAmount();

    BigDecimal getTotalOutstandingAmount();

    Long countLoansByStatus(LoanStatus status);

    Long countActiveLoansByType(LoanType loanType);

    Map<String, Object> getLoanPortfolioSummary();

    Map<String, Object> getMonthlyDisbursementReport(int year, int month);

    Map<String, Object> getLoanCollectionReport(LocalDate startDate, LocalDate endDate);
    
    // ========== LOAN NOTIFICATIONS ==========
    
    void sendEMIReminders();

    void sendOverdueNotifications();

    void sendLoanApprovalNotification(Long loanId);

    void sendLoanDisbursementNotification(Long loanId);
    
    // ========== MAINTENANCE & CLEANUP ==========

    void updateLoanStatuses();

    void processOverduePenalties();

    void generateLoanStatements(Long customerId, int year, int month);
    
    // ========== VALIDATION UTILITIES ==========
    
    boolean isValidLoanNumber(String loanNumber);

    boolean canModifyLoan(Long loanId, User user);

    boolean canDisburseLoan(Long loanId);
    
    boolean canProcessEMI(Long loanId, BigDecimal amount);
}