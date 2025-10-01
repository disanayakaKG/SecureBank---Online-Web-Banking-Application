package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.LoanApplicationRequest;
import com.bank.online_web_bank.dto.response.LoanResponse;
import com.bank.online_web_bank.dto.response.LoanSummaryResponse;
import com.bank.online_web_bank.entity.Loan;
import com.bank.online_web_bank.entity.LoanProduct;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.enums.LoanStatus;
import com.bank.online_web_bank.enums.LoanType;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.exception.custom.LoanNotFoundException;
import com.bank.online_web_bank.exception.custom.ValidationException;
import com.bank.online_web_bank.mapper.LoanMapper;
import com.bank.online_web_bank.repository.LoanRepository;
import com.bank.online_web_bank.repository.LoanProductRepository;
import com.bank.online_web_bank.service.LoanService;
import com.bank.online_web_bank.service.AccountService;
import com.bank.online_web_bank.service.AuditLogService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class LoanServiceImpl implements LoanService {
    
    @Autowired
    private LoanRepository loanRepository;
    
    @Autowired
    private LoanProductRepository loanProductRepository;
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private AuditLogService auditLogService;
    
    // Loan configuration constants
    private static final int MIN_LOAN_TENURE_MONTHS = 12;
    private static final int MAX_LOAN_TENURE_MONTHS = 360; // 30 years
    private static final BigDecimal MIN_LOAN_AMOUNT = new BigDecimal("50000.00");
    private static final BigDecimal MAX_HOME_LOAN_AMOUNT = new BigDecimal("50000000.00"); // 50M
    private static final BigDecimal MAX_PERSONAL_LOAN_AMOUNT = new BigDecimal("5000000.00"); // 5M
    private static final BigDecimal MAX_VEHICLE_LOAN_AMOUNT = new BigDecimal("10000000.00"); // 10M
    private static final BigDecimal MIN_INCOME_MULTIPLIER = new BigDecimal("5"); // Max loan = 5x monthly income
    private static final BigDecimal MAX_EMI_TO_INCOME_RATIO = new BigDecimal("0.5"); // 50%
    
    // ========== LOAN APPLICATION & CREATION ==========
    
    @Override
    public LoanResponse applyForLoan(LoanApplicationRequest request, User applicant) {
        try {
            // Validate application
            validateLoanApplication(request, applicant);
            
            // Check eligibility
            if (!checkLoanEligibility(applicant.getUserId(), request.getLoanType(), request.getPrincipalAmount())) {
                throw new ValidationException("Customer not eligible for requested loan amount");
            }
            
            // Create loan entity
            Loan loan = buildLoanFromRequest(request, applicant);
            loan.setStatus(LoanStatus.PENDING);
            loan.setCreatedAt(LocalDateTime.now());
            
            // Calculate EMI and total interest
            loan.setEmiAmount(calculateEMI(loan.getPrincipalAmount(), loan.getInterestRate(), loan.getTenureMonths()));
            loan.setTotalInterest(calculateTotalInterest(loan.getPrincipalAmount(), loan.getEmiAmount(), loan.getTenureMonths()));
            loan.setRemainingBalance(loan.getPrincipalAmount().add(loan.getTotalInterest()));
            
            // Save loan
            Loan savedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("LOAN_APPLICATION_CREATED", 
                "Loan application created: " + savedLoan.getLoanNumber(), applicant, null);
            
            log.info("Loan application created: {} for customer: {}", savedLoan.getLoanNumber(), applicant.getEmail());
            return LoanMapper.toResponse(savedLoan);
            
        } catch (Exception e) {
            log.error("Error creating loan application: {}", e.getMessage());
            throw new ValidationException("Failed to create loan application: " + e.getMessage());
        }
    }
    
    @Override
    public LoanResponse createLoan(LoanApplicationRequest request, User customer, User createdBy) {
        try {
            // Validate staff permissions
            if (!hasLoanCreationPermission(createdBy)) {
                throw new ValidationException("Insufficient permissions to create loan");
            }
            
            // Create and process loan
            LoanResponse response = applyForLoan(request, customer);
            
            // Log staff action
            auditLogService.logSystemMaintenance("LOAN_CREATED_BY_STAFF", 
                "Loan created by staff: " + response.getLoanNumber(), createdBy, null);
            
            return response;
        } catch (Exception e) {
            log.error("Error creating loan by staff: {}", e.getMessage());
            throw new ValidationException("Failed to create loan: " + e.getMessage());
        }
    }
    
    @Override
    public String generateLoanNumber(LoanType loanType) {
        String prefix = getLoanNumberPrefix(loanType);
        String year = String.valueOf(LocalDate.now().getYear());
        
        // Find the next sequence number
        int sequence = 1;
        String loanNumber;
        do {
            loanNumber = String.format("%s%s%06d", prefix, year, sequence);
            sequence++;
        } while (loanRepository.existsByLoanNumber(loanNumber));
        
        return loanNumber;
    }
    
    // ========== LOAN APPROVAL WORKFLOW ==========
    
    @Override
    public LoanResponse approveLoan(Long loanId, User approvedBy, String comments) {
        try {
            Loan loan = getLoanEntityById(loanId);
            
            // Validate approval permissions
            if (!hasLoanApprovalPermission(approvedBy)) {
                throw new ValidationException("Insufficient permissions to approve loan");
            }
            
            // Validate loan status
            if (loan.getStatus() != LoanStatus.PENDING) {
                throw new ValidationException("Only pending loans can be approved");
            }
            
            // Update loan status
            loan.setStatus(LoanStatus.APPROVED);
            loan.setApprovedById(approvedBy.getUserId());
            loan.setApprovedAt(LocalDateTime.now());
            loan.setUpdatedAt(LocalDateTime.now());
            
            // Save loan
            Loan updatedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("LOAN_APPROVED", 
                String.format("Loan approved: %s, Comments: %s", loan.getLoanNumber(), comments), 
                approvedBy, null);
            
            // Send notification (would implement with NotificationService)
            // notificationService.sendLoanApprovalNotification(loanId);
            
            log.info("Loan approved: {} by: {}", loan.getLoanNumber(), approvedBy.getEmail());
            return LoanMapper.toResponse(updatedLoan);
            
        } catch (Exception e) {
            log.error("Error approving loan: {}", e.getMessage());
            throw new ValidationException("Failed to approve loan: " + e.getMessage());
        }
    }
    
    @Override
    public LoanResponse rejectLoan(Long loanId, String rejectionReason, User rejectedBy) {
        try {
            Loan loan = getLoanEntityById(loanId);
            
            // Validate rejection permissions
            if (!hasLoanApprovalPermission(rejectedBy)) {
                throw new ValidationException("Insufficient permissions to reject loan");
            }
            
            // Validate loan status
            if (loan.getStatus() != LoanStatus.PENDING) {
                throw new ValidationException("Only pending loans can be rejected");
            }
            
            // Update loan status
            loan.setStatus(LoanStatus.REJECTED);
            loan.setRejectionReason(rejectionReason);
            loan.setUpdatedAt(LocalDateTime.now());
            
            // Save loan
            Loan updatedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("LOAN_REJECTED", 
                String.format("Loan rejected: %s, Reason: %s", loan.getLoanNumber(), rejectionReason), 
                rejectedBy, null);
            
            log.info("Loan rejected: {} by: {}", loan.getLoanNumber(), rejectedBy.getEmail());
            return LoanMapper.toResponse(updatedLoan);
            
        } catch (Exception e) {
            log.error("Error rejecting loan: {}", e.getMessage());
            throw new ValidationException("Failed to reject loan: " + e.getMessage());
        }
    }
    
    @Override
    public LoanResponse holdLoan(Long loanId, String reason, User processedBy) {
        try {
            Loan loan = getLoanEntityById(loanId);
            
            // Update loan status
            loan.setStatus(LoanStatus.ON_HOLD);
            loan.setRejectionReason(reason); // Using rejection reason field for hold reason
            loan.setUpdatedAt(LocalDateTime.now());
            
            Loan updatedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("LOAN_ON_HOLD", 
                String.format("Loan put on hold: %s, Reason: %s", loan.getLoanNumber(), reason), 
                processedBy, null);
            
            return LoanMapper.toResponse(updatedLoan);
        } catch (Exception e) {
            log.error("Error putting loan on hold: {}", e.getMessage());
            throw new ValidationException("Failed to put loan on hold: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getPendingLoans() {
        try {
            List<Loan> pendingLoans = loanRepository.findPendingLoans();
            return pendingLoans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving pending loans: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LoanResponse> getLoansByStatus(LoanStatus status, Pageable pageable) {
        try {
            Page<Loan> loans = loanRepository.findByStatusOrderByCreatedAtAsc(status, pageable);
            return loans.map(LoanMapper::toResponse);
        } catch (Exception e) {
            log.error("Error retrieving loans by status: {}", e.getMessage());
            return Page.empty();
        }
    }
    
    // ========== LOAN DISBURSEMENT ==========
    
    @Override
    public LoanResponse disburseLoan(Long loanId, Long disbursementAccountId, User processedBy) {
        try {
            Loan loan = getLoanEntityById(loanId);
            
            // Validate disbursement
            if (!canDisburseLoan(loanId)) {
                throw new ValidationException("Loan cannot be disbursed in current status");
            }
            
            // Get disbursement account
            Account disbursementAccount = accountService.getAccountEntityById(disbursementAccountId);
            if (disbursementAccount.getStatus() != AccountStatus.ACTIVE) {
                throw new ValidationException("Disbursement account is not active");
            }
            
            // Credit the loan amount to customer account
            accountService.creditAccount(disbursementAccountId, loan.getPrincipalAmount(), 
                "Loan disbursement - " + loan.getLoanNumber(), processedBy);
            
            // Update loan status
            loan.setStatus(LoanStatus.ACTIVE);
            loan.setDisbursedAt(LocalDateTime.now());
            loan.setDisbursementAccountId(disbursementAccountId);
            loan.setNextEmiDate(calculateNextEMIDate(loan.getDisbursedAt(), loan.getPaymentsMade()));
            loan.setUpdatedAt(LocalDateTime.now());
            
            Loan updatedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("LOAN_DISBURSED", 
                String.format("Loan disbursed: %s, Amount: %s, Account: %s", 
                    loan.getLoanNumber(), loan.getPrincipalAmount(), disbursementAccountId), 
                processedBy, null);
            
            log.info("Loan disbursed: {} to account: {}", loan.getLoanNumber(), disbursementAccountId);
            return LoanMapper.toResponse(updatedLoan);
            
        } catch (Exception e) {
            log.error("Error disbursing loan: {}", e.getMessage());
            throw new ValidationException("Failed to disburse loan: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansReadyForDisbursement() {
        try {
            List<Loan> approvedLoans = loanRepository.findByStatus(LoanStatus.APPROVED);
            return approvedLoans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving loans ready for disbursement: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== LOAN RETRIEVAL ==========
    
    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long loanId) {
        Loan loan = getLoanEntityById(loanId);
        return LoanMapper.toResponse(loan);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Loan getLoanEntityById(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with ID: " + loanId));
    }
    
    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanByNumber(String loanNumber) {
        Optional<Loan> loanOpt = loanRepository.findByLoanNumber(loanNumber);
        return loanOpt.map(LoanMapper::toResponse).orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getCustomerLoans(Long customerId) {
        try {
            List<Loan> loans = loanRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
            return loans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving customer loans: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LoanResponse> getCustomerLoans(Long customerId, Pageable pageable) {
        try {
            // Get all customer loans first
            List<Loan> allCustomerLoans = loanRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
            
            // Apply pagination manually
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), allCustomerLoans.size());
            
            List<Loan> pagedLoans = start < allCustomerLoans.size() ? 
                allCustomerLoans.subList(start, end) : new ArrayList<>();
            
            List<LoanResponse> loanResponses = pagedLoans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
            
            return new PageImpl<>(loanResponses, pageable, allCustomerLoans.size());
        } catch (Exception e) {
            log.error("Error retrieving customer loans with pagination: {}", e.getMessage());
            return Page.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getCustomerActiveLoans(Long customerId) {
        try {
            List<Loan> activeLoans = loanRepository.findByCustomerIdAndStatus(customerId, LoanStatus.ACTIVE);
            return activeLoans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving customer active loans: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanSummaryResponse> getCustomerLoanSummary(Long customerId) {
        try {
            List<Loan> loans = loanRepository.findByCustomerId(customerId);
            return loans.stream()
                    .map(LoanMapper::toSummaryResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving customer loan summary: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getCustomerLoansByStatus(Long customerId, LoanStatus status) {
        try {
            List<Loan> loans = loanRepository.findByCustomerIdAndStatus(customerId, status);
            return loans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving customer loans by status: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public LoanResponse cancelLoanApplication(Long loanId, String reason, User cancelledBy) {
        try {
            Loan loan = getLoanEntityById(loanId);
            
            // Validate that loan can be cancelled
            if (!LoanStatus.PENDING.equals(loan.getStatus()) && !LoanStatus.UNDER_REVIEW.equals(loan.getStatus())) {
                throw new ValidationException("Only pending or under review loans can be cancelled");
            }
            
            // Validate that customer owns this loan
            if (!loan.getCustomerId().equals(cancelledBy.getUserId())) {
                throw new ValidationException("Customer can only cancel their own loan applications");
            }
            
            // Update loan status to cancelled
            loan.setStatus(LoanStatus.CANCELLED);
            loan.setRejectionReason(reason != null ? reason : "Cancelled by customer");
            loan.setUpdatedAt(LocalDateTime.now());
            
            Loan savedLoan = loanRepository.save(loan);
            
            // Create audit log
            auditLogService.createAuditLog(
                cancelledBy,
                "LOAN_APPLICATION_CANCELLED",
                "Loan application " + loanId + " cancelled by customer. Reason: " + reason,
                null
            );
            
            log.info("Loan application {} cancelled successfully by customer {}", loanId, cancelledBy.getUserId());
            return LoanMapper.toResponse(savedLoan);
            
        } catch (Exception e) {
            log.error("Error cancelling loan application {}: {}", loanId, e.getMessage());
            throw e;
        }
    }
    
    // ========== EMI MANAGEMENT ==========
    
    @Override
    public BigDecimal calculateEMI(BigDecimal principalAmount, BigDecimal interestRate, int tenureMonths) {
        try {
            // Convert annual interest rate to monthly rate
            BigDecimal monthlyRate = interestRate.divide(new BigDecimal("1200"), 10, RoundingMode.HALF_UP);
            
            // EMI formula: P * r * (1 + r)^n / ((1 + r)^n - 1)
            BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
            BigDecimal onePlusRPowerN = onePlusR.pow(tenureMonths);
            
            BigDecimal numerator = principalAmount.multiply(monthlyRate).multiply(onePlusRPowerN);
            BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE);
            
            return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.error("Error calculating EMI: {}", e.getMessage());
            throw new ValidationException("Failed to calculate EMI");
        }
    }
    
    @Override
    public BigDecimal calculateTotalInterest(BigDecimal principalAmount, BigDecimal emiAmount, int tenureMonths) {
        try {
            BigDecimal totalPayable = emiAmount.multiply(new BigDecimal(tenureMonths));
            return totalPayable.subtract(principalAmount);
        } catch (Exception e) {
            log.error("Error calculating total interest: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    public LoanResponse processEMIPayment(Long loanId, BigDecimal paymentAmount, Long fromAccountId, User processedBy) {
        try {
            Loan loan = getLoanEntityById(loanId);
            
            // Validate EMI payment
            if (!canProcessEMI(loanId, paymentAmount)) {
                throw new ValidationException("EMI payment cannot be processed");
            }
            
            // Debit from customer account
            accountService.debitAccount(fromAccountId, paymentAmount, 
                "EMI payment - " + loan.getLoanNumber(), processedBy);
            
            // Update loan details
            loan.setRemainingBalance(loan.getRemainingBalance().subtract(paymentAmount));
            loan.setLastPaymentDate(LocalDate.now());
            loan.setPaymentsMade(loan.getPaymentsMade() + 1);
            loan.setNextEmiDate(calculateNextEMIDate(loan.getDisbursedAt(), loan.getPaymentsMade()));
            loan.setUpdatedAt(LocalDateTime.now());
            
            // Check if loan is fully paid
            if (loan.getRemainingBalance().compareTo(BigDecimal.ZERO) <= 0) {
                loan.setStatus(LoanStatus.CLOSED);
            }
            
            Loan updatedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("EMI_PAYMENT_PROCESSED", 
                String.format("EMI payment processed: %s, Amount: %s, From Account: %s", 
                    loan.getLoanNumber(), paymentAmount, fromAccountId), 
                processedBy, null);
            
            log.info("EMI payment processed: {} - Amount: {}", loan.getLoanNumber(), paymentAmount);
            return LoanMapper.toResponse(updatedLoan);
            
        } catch (Exception e) {
            log.error("Error processing EMI payment: {}", e.getMessage());
            throw new ValidationException("Failed to process EMI payment: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansWithUpcomingEMI(LocalDate date) {
        try {
            List<Loan> upcomingLoans = loanRepository.findLoansWithUpcomingEmi(date);
            return upcomingLoans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving loans with upcoming EMI: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getOverdueLoans() {
        try {
            List<Loan> overdueLoans = loanRepository.findOverdueLoans(LocalDate.now());
            return overdueLoans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving overdue loans: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public LocalDate calculateNextEMIDate(LocalDate disbursementDate, int paymentsMade) {
        return disbursementDate.plusMonths(paymentsMade + 1);
    }
    
    // ========== LOAN MANAGEMENT ==========
    
    @Override
    public LoanResponse updateLoanStatus(Long loanId, LoanStatus newStatus, String reason, User updatedBy) {
        try {
            Loan loan = getLoanEntityById(loanId);
            LoanStatus oldStatus = loan.getStatus();
            
            // Validate status change
            if (!isValidStatusTransition(oldStatus, newStatus)) {
                throw new ValidationException("Invalid status transition from " + oldStatus + " to " + newStatus);
            }
            
            loan.setStatus(newStatus);
            loan.setUpdatedAt(LocalDateTime.now());
            
            Loan updatedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("LOAN_STATUS_UPDATED", 
                String.format("Loan status updated: %s, From: %s, To: %s, Reason: %s", 
                    loan.getLoanNumber(), oldStatus, newStatus, reason), 
                updatedBy, null);
            
            return LoanMapper.toResponse(updatedLoan);
        } catch (Exception e) {
            log.error("Error updating loan status: {}", e.getMessage());
            throw new ValidationException("Failed to update loan status: " + e.getMessage());
        }
    }
    
    @Override
    public LoanResponse closeLoan(Long loanId, String reason, User closedBy) {
        try {
            Loan loan = getLoanEntityById(loanId);
            
            if (loan.getStatus() != LoanStatus.ACTIVE) {
                throw new ValidationException("Only active loans can be closed");
            }
            
            loan.setStatus(LoanStatus.CLOSED);
            loan.setRemainingBalance(BigDecimal.ZERO);
            loan.setUpdatedAt(LocalDateTime.now());
            
            Loan updatedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("LOAN_CLOSED", 
                String.format("Loan closed: %s, Reason: %s", loan.getLoanNumber(), reason), 
                closedBy, null);
            
            return LoanMapper.toResponse(updatedLoan);
        } catch (Exception e) {
            log.error("Error closing loan: {}", e.getMessage());
            throw new ValidationException("Failed to close loan: " + e.getMessage());
        }
    }
    
    @Override
    public LoanResponse prepayLoan(Long loanId, BigDecimal prepaymentAmount, Long fromAccountId, User processedBy) {
        try {
            Loan loan = getLoanEntityById(loanId);
            
            if (loan.getStatus() != LoanStatus.ACTIVE) {
                throw new ValidationException("Only active loans can be prepaid");
            }
            
            if (prepaymentAmount.compareTo(loan.getRemainingBalance()) > 0) {
                throw new ValidationException("Prepayment amount cannot exceed remaining balance");
            }
            
            // Debit from customer account
            accountService.debitAccount(fromAccountId, prepaymentAmount, 
                "Loan prepayment - " + loan.getLoanNumber(), processedBy);
            
            // Update loan
            loan.setRemainingBalance(loan.getRemainingBalance().subtract(prepaymentAmount));
            loan.setUpdatedAt(LocalDateTime.now());
            
            // Close loan if fully paid
            if (loan.getRemainingBalance().compareTo(BigDecimal.ZERO) <= 0) {
                loan.setStatus(LoanStatus.CLOSED);
            }
            
            Loan updatedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("LOAN_PREPAYMENT", 
                String.format("Loan prepayment: %s, Amount: %s", loan.getLoanNumber(), prepaymentAmount), 
                processedBy, null);
            
            return LoanMapper.toResponse(updatedLoan);
        } catch (Exception e) {
            log.error("Error processing loan prepayment: {}", e.getMessage());
            throw new ValidationException("Failed to process loan prepayment: " + e.getMessage());
        }
    }
    
    @Override
    public LoanResponse restructureLoan(Long loanId, BigDecimal newInterestRate, int newTenureMonths, 
                                      String reason, User processedBy) {
        try {
            Loan loan = getLoanEntityById(loanId);
            
            if (loan.getStatus() != LoanStatus.ACTIVE) {
                throw new ValidationException("Only active loans can be restructured");
            }
            
            // Validate new terms
            if (newTenureMonths < MIN_LOAN_TENURE_MONTHS || newTenureMonths > MAX_LOAN_TENURE_MONTHS) {
                throw new ValidationException("Invalid loan tenure for restructuring");
            }
            
            // Update loan terms
            loan.setInterestRate(newInterestRate);
            loan.setTenureMonths(newTenureMonths);
            
            // Recalculate EMI
            loan.setEmiAmount(calculateEMI(loan.getRemainingBalance(), newInterestRate, newTenureMonths));
            loan.setUpdatedAt(LocalDateTime.now());
            
            Loan updatedLoan = loanRepository.save(loan);
            
            // Log audit
            auditLogService.logSystemMaintenance("LOAN_RESTRUCTURED", 
                String.format("Loan restructured: %s, New Rate: %s, New Tenure: %s, Reason: %s", 
                    loan.getLoanNumber(), newInterestRate, newTenureMonths, reason), 
                processedBy, null);
            
            return LoanMapper.toResponse(updatedLoan);
        } catch (Exception e) {
            log.error("Error restructuring loan: {}", e.getMessage());
            throw new ValidationException("Failed to restructure loan: " + e.getMessage());
        }
    }
    
    // ========== LOAN SEARCH & FILTERING ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> searchLoans(String searchTerm) {
        try {
            List<Loan> loans = loanRepository.searchLoans(searchTerm);
            return loans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching loans: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansByType(LoanType loanType) {
        try {
            List<Loan> loans = loanRepository.findByLoanType(loanType);
            return loans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving loans by type: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansByTypeAndStatus(LoanType loanType, LoanStatus status) {
        try {
            List<Loan> loans = loanRepository.findByLoanTypeAndStatus(loanType, status);
            return loans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving loans by type and status: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansByAmountRange(Long customerId, BigDecimal minAmount, BigDecimal maxAmount) {
        try {
            List<Loan> loans = loanRepository.findByCustomerAndAmountRange(customerId, minAmount, maxAmount);
            return loans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving loans by amount range: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansByDateRange(LocalDate startDate, LocalDate endDate) {
        try {
            List<Loan> loans = loanRepository.findLoansByDateRange(startDate, endDate);
            return loans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving loans by date range: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getDisbursedLoansByDateRange(LocalDate startDate, LocalDate endDate) {
        try {
            List<Loan> loans = loanRepository.findDisbursedLoansByDateRange(startDate, endDate);
            return loans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving disbursed loans by date range: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== LOAN ELIGIBILITY & VALIDATION ==========
    
    @Override
    public boolean checkLoanEligibility(Long customerId, LoanType loanType, BigDecimal requestedAmount) {
        try {
            // Check if customer has existing active loans for certain types
            if (loanType == LoanType.HOME_LOAN || loanType == LoanType.CAR_LOAN) {
                List<Loan> existingLoans = loanRepository.findByCustomerIdAndLoanType(customerId, loanType);
                boolean hasActiveLoan = existingLoans.stream()
                        .anyMatch(loan -> loan.getStatus() == LoanStatus.ACTIVE || loan.getStatus() == LoanStatus.APPROVED);
                if (hasActiveLoan) {
                    return false; // Only one home/vehicle loan at a time
                }
            }
            
            // Check amount limits
            BigDecimal maxAmount = getMaxLoanAmount(loanType);
            if (requestedAmount.compareTo(maxAmount) > 0) {
                return false;
            }
            
            // Check minimum amount
            if (requestedAmount.compareTo(MIN_LOAN_AMOUNT) < 0) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.error("Error checking loan eligibility: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public BigDecimal calculateMaximumLoanAmount(Long customerId, BigDecimal monthlyIncome) {
        try {
            // Simple calculation: 5x monthly income or type-specific limit, whichever is lower
            BigDecimal incomeBasedLimit = monthlyIncome.multiply(MIN_INCOME_MULTIPLIER);
            
            // Can be enhanced with credit score, existing obligations, etc.
            return incomeBasedLimit;
        } catch (Exception e) {
            log.error("Error calculating maximum loan amount: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    public boolean validateLoanApplication(LoanApplicationRequest request, User customer) {
        try {
            // Validate required fields
            if (request.getPrincipalAmount() == null || request.getPrincipalAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Valid principal amount is required");
            }

            if (request.getTenureInMonths() < MIN_LOAN_TENURE_MONTHS || request.getTenureInMonths() > MAX_LOAN_TENURE_MONTHS) {
                throw new ValidationException("Invalid loan tenure");
            }
            
            if (request.getMonthlyIncome() == null || request.getMonthlyIncome().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Valid monthly income is required");
            }
            
            // Validate EMI to income ratio
            BigDecimal emi = calculateEMI(request.getPrincipalAmount(), request.getInterestRate(), request.getTenureInMonths());
            BigDecimal emiRatio = emi.divide(request.getMonthlyIncome(), 4, RoundingMode.HALF_UP);
            
            if (emiRatio.compareTo(MAX_EMI_TO_INCOME_RATIO) > 0) {
                throw new ValidationException("EMI exceeds maximum allowed percentage of monthly income");
            }
            
            return true;
        } catch (Exception e) {
            log.error("Loan application validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasActiveLoan(Long customerId) {
        try {
            List<Loan> activeLoans = loanRepository.findByCustomerIdAndStatus(customerId, LoanStatus.ACTIVE);
            return !activeLoans.isEmpty();
        } catch (Exception e) {
            log.error("Error checking for active loans: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public int getCustomerCreditScore(Long customerId) {
        // Simplified credit score calculation
        // In real implementation, this would integrate with credit bureau APIs
        try {
            List<Loan> customerLoans = loanRepository.findByCustomerId(customerId);
            
            int baseScore = 750; // Base credit score
            
            // Reduce score for rejected loans
            long rejectedLoans = customerLoans.stream()
                    .filter(loan -> loan.getStatus() == LoanStatus.REJECTED)
                    .count();
            baseScore -= (int) (rejectedLoans * 50);
            
            // Increase score for successfully closed loans
            long closedLoans = customerLoans.stream()
                    .filter(loan -> loan.getStatus() == LoanStatus.CLOSED)
                    .count();
            baseScore += (int) (closedLoans * 25);
            
            return Math.max(300, Math.min(850, baseScore)); // Credit score range 300-850
        } catch (Exception e) {
            log.error("Error calculating credit score: {}", e.getMessage());
            return 650; // Default score
        }
    }
    
    // ========== LOAN ANALYTICS & REPORTING ==========
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalActiveLoanAmount() {
        try {
            BigDecimal total = loanRepository.getTotalActiveLoanAmount();
            return total != null ? total : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("Error getting total active loan amount: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalOutstandingAmount() {
        try {
            BigDecimal total = loanRepository.getTotalOutstandingAmount();
            return total != null ? total : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("Error getting total outstanding amount: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long countLoansByStatus(LoanStatus status) {
        try {
            return loanRepository.countLoansByStatus(status);
        } catch (Exception e) {
            log.error("Error counting loans by status: {}", e.getMessage());
            return 0L;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long countActiveLoansByType(LoanType loanType) {
        try {
            return loanRepository.countActiveLoansByType(loanType);
        } catch (Exception e) {
            log.error("Error counting active loans by type: {}", e.getMessage());
            return 0L;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getLoanPortfolioSummary() {
        try {
            Map<String, Object> summary = new HashMap<>();
            
            summary.put("totalActiveLoans", countLoansByStatus(LoanStatus.ACTIVE));
            summary.put("totalActiveLoanAmount", getTotalActiveLoanAmount());
            summary.put("totalOutstandingAmount", getTotalOutstandingAmount());
            summary.put("pendingApprovals", countLoansByStatus(LoanStatus.PENDING));
            summary.put("homeLoans", countActiveLoansByType(LoanType.HOME_LOAN));
            summary.put("personalLoans", countActiveLoansByType(LoanType.PERSONAL_LOAN));
            summary.put("vehicleLoans", countActiveLoansByType(LoanType.CAR_LOAN));
            
            return summary;
        } catch (Exception e) {
            log.error("Error getting loan portfolio summary: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getMonthlyDisbursementReport(int year, int month) {
        try {
            LocalDate startDate = LocalDate.of(year, month, 1);
            LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
            
            List<Loan> disbursedLoans = loanRepository.findDisbursedLoansByDateRange(startDate, endDate);
            
            Map<String, Object> report = new HashMap<>();
            report.put("totalDisbursements", disbursedLoans.size());
            report.put("totalAmount", disbursedLoans.stream()
                    .map(Loan::getPrincipalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            report.put("loans", disbursedLoans.stream()
                    .map(LoanMapper::toResponse)
                    .collect(Collectors.toList()));
            
            return report;
        } catch (Exception e) {
            log.error("Error getting monthly disbursement report: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getLoanCollectionReport(LocalDate startDate, LocalDate endDate) {
        try {
            // This would typically involve loan transaction data
            // For now, returning basic structure
            Map<String, Object> report = new HashMap<>();
            report.put("reportPeriod", startDate + " to " + endDate);
            report.put("totalCollections", BigDecimal.ZERO);
            report.put("overdueAmount", BigDecimal.ZERO);
            
            return report;
        } catch (Exception e) {
            log.error("Error getting loan collection report: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    // ========== LOAN NOTIFICATIONS ==========
    
    @Override
    public void sendEMIReminders() {
        try {
            LocalDate reminderDate = LocalDate.now().plusDays(3); // 3 days before EMI
            List<Loan> upcomingLoans = loanRepository.findLoansWithUpcomingEmi(reminderDate);
            
            for (Loan loan : upcomingLoans) {
                // Would integrate with NotificationService
                log.info("EMI reminder needed for loan: {}", loan.getLoanNumber());
            }
        } catch (Exception e) {
            log.error("Error sending EMI reminders: {}", e.getMessage());
        }
    }
    
    @Override
    public void sendOverdueNotifications() {
        try {
            List<Loan> overdueLoans = loanRepository.findOverdueLoans(LocalDate.now());
            
            for (Loan loan : overdueLoans) {
                // Would integrate with NotificationService
                log.info("Overdue notification needed for loan: {}", loan.getLoanNumber());
            }
        } catch (Exception e) {
            log.error("Error sending overdue notifications: {}", e.getMessage());
        }
    }
    
    @Override
    public void sendLoanApprovalNotification(Long loanId) {
        try {
            // Would integrate with NotificationService
            log.info("Loan approval notification needed for loan ID: {}", loanId);
        } catch (Exception e) {
            log.error("Error sending loan approval notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void sendLoanDisbursementNotification(Long loanId) {
        try {
            // Would integrate with NotificationService  
            log.info("Loan disbursement notification needed for loan ID: {}", loanId);
        } catch (Exception e) {
            log.error("Error sending loan disbursement notification: {}", e.getMessage());
        }
    }
    
    // ========== MAINTENANCE & CLEANUP ==========
    
    @Override
    @Transactional
    public void updateLoanStatuses() {
        try {
            // Update overdue loans
            List<Loan> overdueLoans = loanRepository.findOverdueLoans(LocalDate.now());
            for (Loan loan : overdueLoans) {
                if (loan.getStatus() == LoanStatus.ACTIVE) {
                    // Could add an OVERDUE status to enum
                    log.info("Loan {} is overdue", loan.getLoanNumber());
                }
            }
        } catch (Exception e) {
            log.error("Error updating loan statuses: {}", e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public void processOverduePenalties() {
        try {
            List<Loan> overdueLoans = loanRepository.findOverdueLoans(LocalDate.now());
            
            for (Loan loan : overdueLoans) {
                // Calculate and apply penalty
                BigDecimal penaltyAmount = loan.getEmiAmount().multiply(new BigDecimal("0.02")); // 2% penalty
                loan.setRemainingBalance(loan.getRemainingBalance().add(penaltyAmount));
                loanRepository.save(loan);
                
                log.info("Penalty applied to loan: {} - Amount: {}", loan.getLoanNumber(), penaltyAmount);
            }
        } catch (Exception e) {
            log.error("Error processing overdue penalties: {}", e.getMessage());
        }
    }
    
    @Override
    public void generateLoanStatements(Long customerId, int year, int month) {
        try {
            List<Loan> customerLoans = loanRepository.findByCustomerId(customerId);
            for (Loan loan : customerLoans) {
                if (loan.getStatus() == LoanStatus.ACTIVE || loan.getStatus() == LoanStatus.CLOSED) {
                    // Generate statement logic would go here
                    log.info("Generated statement for loan: {} for period: {}/{}", 
                        loan.getLoanNumber(), month, year);
                }
            }
        } catch (Exception e) {
            log.error("Error generating loan statements: {}", e.getMessage());
        }
    }
    
    // ========== VALIDATION UTILITIES ==========
    
    @Override
    public boolean isValidLoanNumber(String loanNumber) {
        return loanNumber != null && loanNumber.matches("^(HL|PL|VL|BL)\\d{10}$");
    }
    
    @Override
    public boolean canModifyLoan(Long loanId, User user) {
        try {
            Loan loan = getLoanEntityById(loanId);
            return loan.getStatus() == LoanStatus.PENDING || 
                   loan.getStatus() == LoanStatus.APPROVED ||
                   hasLoanManagementPermission(user);
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public boolean canDisburseLoan(Long loanId) {
        try {
            Loan loan = getLoanEntityById(loanId);
            return loan.getStatus() == LoanStatus.APPROVED;
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public boolean canProcessEMI(Long loanId, BigDecimal amount) {
        try {
            Loan loan = getLoanEntityById(loanId);
            return loan.getStatus() == LoanStatus.ACTIVE && 
                   amount.compareTo(BigDecimal.ZERO) > 0 &&
                   amount.compareTo(loan.getRemainingBalance()) <= 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private Loan buildLoanFromRequest(LoanApplicationRequest request, User customer) {
        // Find loan product by loan type
        List<LoanProduct> loanProducts = loanProductRepository.findByLoanTypeAndIsActive(request.getLoanType(), true);
        if (loanProducts.isEmpty()) {
            throw new ValidationException("No active loan product found for loan type: " + request.getLoanType());
        }
        
        // Use the first active loan product for the given type
        LoanProduct loanProduct = loanProducts.get(0);
        
        return Loan.builder()
                .loanNumber(generateLoanNumber(request.getLoanType()))
                .customerId(customer.getUserId())
                .loanProduct(loanProduct)
                .loanType(request.getLoanType())
                .principalAmount(request.getPrincipalAmount())
                .interestRate(request.getInterestRate())
                .tenureMonths(request.getTenureInMonths())
                .purpose(request.getPurpose())
                .monthlyIncome(request.getMonthlyIncome())
                .paymentsMade(0)
                .remainingBalance(request.getPrincipalAmount())
                .build();
    }
    
    private String getLoanNumberPrefix(LoanType loanType) {
        switch (loanType) {
            case HOME_LOAN: return "HL";
            case PERSONAL_LOAN: return "PL";
            case CAR_LOAN: return "VL";
            case BUSINESS_LOAN: return "BL";
            default: return "LN";
        }
    }
    
    private BigDecimal getMaxLoanAmount(LoanType loanType) {
        switch (loanType) {
            case HOME_LOAN: return MAX_HOME_LOAN_AMOUNT;
            case PERSONAL_LOAN: return MAX_PERSONAL_LOAN_AMOUNT;
            case CAR_LOAN: return MAX_VEHICLE_LOAN_AMOUNT;
            case BUSINESS_LOAN: return MAX_PERSONAL_LOAN_AMOUNT;
            default: return MAX_PERSONAL_LOAN_AMOUNT;
        }
    }
    
    private boolean hasLoanCreationPermission(User user) {
        return user.getRole() == UserRole.BANK_MANAGER || 
               user.getRole() == UserRole.LOAN_MANAGER ||
               user.getRole() == UserRole.CASHIER;
    }
    
    private boolean hasLoanApprovalPermission(User user) {
        return user.getRole() == UserRole.BANK_MANAGER || 
               user.getRole() == UserRole.LOAN_MANAGER;
    }
    
    private boolean hasLoanManagementPermission(User user) {
        return user.getRole() == UserRole.BANK_MANAGER || 
               user.getRole() == UserRole.LOAN_MANAGER ||
               user.getRole() == UserRole.IT_PERSONNEL;
    }
    
    private boolean isValidStatusTransition(LoanStatus from, LoanStatus to) {
        switch (from) {
            case PENDING:
                return to == LoanStatus.APPROVED || to == LoanStatus.REJECTED || to == LoanStatus.ON_HOLD;
            case APPROVED:
                return to == LoanStatus.ACTIVE || to == LoanStatus.REJECTED;
            case ACTIVE:
                return to == LoanStatus.CLOSED;
            case ON_HOLD:
                return to == LoanStatus.PENDING || to == LoanStatus.REJECTED;
            default:
                return false;
        }
    }
}