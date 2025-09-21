package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.LoanApplicationRequest;
import com.bank.online_web_bank.dto.response.LoanResponse;
import com.bank.online_web_bank.dto.response.LoanSummaryResponse;
import com.bank.online_web_bank.entity.Loan;
import com.bank.online_web_bank.entity.LoanProduct;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.LoanStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * LoanMapper - Simple and comprehensive mapper for Loan entity
 * University Level Implementation for Sri Lankan banking system
 */
public class LoanMapper {
    
    // LoanApplicationRequest → Loan entity
    public static Loan toEntity(LoanApplicationRequest request, LoanProduct loanProduct, User customer, String loanNumber) {
        if (request == null || loanProduct == null || customer == null) {
            return null;
        }
        
        // Calculate EMI
        BigDecimal monthlyEmi = calculateEMI(
            request.getLoanAmount(), 
            loanProduct.getCurrentInterestRate(), 
            request.getTenureInMonths()
        );
        
        // Calculate total interest
        BigDecimal totalInterest = monthlyEmi.multiply(BigDecimal.valueOf(request.getTenureInMonths()))
                                           .subtract(request.getLoanAmount());
        
        return Loan.builder()
                .loanNumber(loanNumber)
                .customerId(customer.getUserId())
                .loanProduct(loanProduct)
                .loanType(request.getLoanType())
                .status(LoanStatus.PENDING)
                .principalAmount(request.getLoanAmount())
                .interestRate(loanProduct.getCurrentInterestRate())
                .tenureMonths(request.getTenureInMonths())
                .emiAmount(monthlyEmi)
                .remainingBalance(request.getLoanAmount())
                .totalInterest(totalInterest)
                .purpose(request.getPurpose())
                .monthlyIncome(request.getMonthlyIncome())
                .paymentsMade(0)
                .build();
    }
    
    // Loan entity → LoanResponse
    public static LoanResponse toResponse(Loan loan) {
        if (loan == null) {
            return null;
        }
        
        return LoanResponse.builder()
                .loanId(loan.getLoanId())
                .loanNumber(loan.getLoanNumber())
                .customerId(loan.getCustomerId())
                .loanType(loan.getLoanType())
                .status(loan.getStatus())
                .loanProductId(loan.getLoanProduct() != null ? loan.getLoanProduct().getProductId() : null)
                .loanProductName(loan.getLoanProduct() != null ? loan.getLoanProduct().getProductName() : null)
                .principalAmount(loan.getPrincipalAmount())
                .interestRate(loan.getInterestRate())
                .tenureMonths(loan.getTenureMonths())
                .emiAmount(loan.getEmiAmount())
                .remainingBalance(loan.getRemainingBalance())
                .totalInterest(loan.getTotalInterest())
                .purpose(loan.getPurpose())
                .monthlyIncome(loan.getMonthlyIncome())
                .approvedById(loan.getApprovedById())
                .approvedAt(loan.getApprovedAt())
                .rejectionReason(loan.getRejectionReason())
                .disbursedAt(loan.getDisbursedAt())
                .disbursementAccountId(loan.getDisbursementAccountId())
                .nextEmiDate(loan.getNextEmiDate())
                .lastPaymentDate(loan.getLastPaymentDate())
                .paymentsMade(loan.getPaymentsMade())
                .createdAt(loan.getCreatedAt())
                .updatedAt(loan.getUpdatedAt())
                .build();
    }
    
    // Loan entity → LoanSummaryResponse
    public static LoanSummaryResponse toSummaryResponse(Loan loan) {
        if (loan == null) {
            return null;
        }
        
        return LoanSummaryResponse.builder()
                .loanId(loan.getLoanId())
                .loanNumber(loan.getLoanNumber())
                .loanType(loan.getLoanType())
                .status(loan.getStatus())
                .principalAmount(loan.getPrincipalAmount())
                .remainingBalance(loan.getRemainingBalance())
                .emiAmount(loan.getEmiAmount())
                .nextEmiDate(loan.getNextEmiDate())
                .paymentsMade(loan.getPaymentsMade())
                .totalTenure(loan.getTenureMonths())
                .isOverdue(isEmiOverdue(loan))
                .completionPercentage(calculateCompletionPercentage(loan))
                .build();
    }
    
    // Helper method to calculate EMI
    public static BigDecimal calculateEMI(BigDecimal principal, BigDecimal annualRate, Integer tenureMonths) {
        if (principal == null || annualRate == null || tenureMonths == null || tenureMonths == 0) {
            return BigDecimal.ZERO;
        }
        
        if (annualRate.equals(BigDecimal.ZERO)) {
            return principal.divide(BigDecimal.valueOf(tenureMonths), 2, RoundingMode.HALF_UP);
        }
        
        // Monthly interest rate
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(100 * 12), 6, RoundingMode.HALF_UP);
        
        // EMI calculation using compound interest formula
        BigDecimal factor = monthlyRate.add(BigDecimal.ONE).pow(tenureMonths);
        BigDecimal emi = principal.multiply(monthlyRate).multiply(factor)
                                 .divide(factor.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
        
        return emi;
    }
    
    // Helper method to calculate completion percentage
    public static BigDecimal calculateCompletionPercentage(Loan loan) {
        if (loan == null || loan.getPrincipalAmount() == null || loan.getRemainingBalance() == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal paidAmount = loan.getPrincipalAmount().subtract(loan.getRemainingBalance());
        return paidAmount.divide(loan.getPrincipalAmount(), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
    }
    
    // Helper method to check if EMI is overdue
    public static boolean isEmiOverdue(Loan loan) {
        if (loan == null || !loan.isActive() || loan.getNextEmiDate() == null) {
            return false;
        }
        return loan.getNextEmiDate().isBefore(LocalDate.now());
    }
    
    // Validation helper for loan application
    public static boolean isValidLoanApplication(LoanApplicationRequest request, LoanProduct product) {
        if (request == null || product == null) {
            return false;
        }
        
        // Check if loan amount is within product limits
        if (!product.isValidAmount(request.getLoanAmount())) {
            return false;
        }
        
        // Check if tenure is within product limits
        if (!product.isValidTenure(request.getTenureInMonths())) {
            return false;
        }
        
        // Check debt-to-income ratio
        if (!request.hasValidDebtToIncomeRatio()) {
            return false;
        }
        
        return true;
    }
    
    // Helper to determine if loan needs manual approval
    public static boolean needsManualApproval(LoanApplicationRequest request) {
        if (request == null) {
            return true;
        }
        
        // High value loans need approval
        if (request.isHighValueLoan()) {
            return true;
        }
        
        // Long term loans need approval
        if (request.isLongTermLoan()) {
            return true;
        }
        
        // Special cases need approval
        if (request.needsSpecialApproval()) {
            return true;
        }
        
        return false;
    }
    
    // Update loan with approval information
    public static void updateWithApproval(Loan loan, User approvedBy) {
        if (loan != null && approvedBy != null) {
            loan.approve(approvedBy.getUserId());
        }
    }
    
    // Update loan with rejection information
    public static void updateWithRejection(Loan loan, String rejectionReason) {
        if (loan != null) {
            loan.reject(rejectionReason);
        }
    }
    
    // Helper to create loan number
    public static String generateLoanNumber(LoanProduct product, Long sequence) {
        if (product == null || sequence == null) {
            return "LN" + System.currentTimeMillis();
        }
        
        String prefix = "LN";
        String year = String.valueOf(LocalDate.now().getYear());
        String productCode = product.getProductCode().substring(0, 2).toUpperCase();
        String sequenceStr = String.format("%06d", sequence);
        
        return prefix + year + productCode + sequenceStr;
    }
}
