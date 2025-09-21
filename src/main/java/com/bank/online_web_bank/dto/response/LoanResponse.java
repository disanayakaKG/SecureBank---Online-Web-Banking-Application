package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.LoanStatus;
import com.bank.online_web_bank.enums.LoanType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * LoanResponse - Comprehensive DTO for Loan entity
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanResponse {
    
    // Basic loan information - matches Loan entity
    private Long loanId;
    private String loanNumber;
    private Long customerId;
    private LoanType loanType;
    private LoanStatus status;
    
    // Loan product information
    private Long loanProductId;
    private String loanProductName;
    
    // Financial details
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private Integer tenureMonths;
    private BigDecimal emiAmount;
    private BigDecimal remainingBalance;
    private BigDecimal totalInterest;
    
    // Application details
    private String purpose;
    private BigDecimal monthlyIncome;
    
    // Approval information
    private Long approvedById;
    private String approvedByName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approvedAt;
    private String rejectionReason;
    
    // Disbursement tracking
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate disbursedAt;
    private Long disbursementAccountId;
    private String disbursementAccountNumber;
    
    // Payment tracking
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate nextEmiDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate lastPaymentDate;
    private Integer paymentsMade;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    
    // Helper methods for display formatting
    public String getFormattedPrincipalAmount() {
        return principalAmount != null ? "LKR " + String.format("%,.2f", principalAmount) : "LKR 0.00";
    }
    
    public String getFormattedEmiAmount() {
        return emiAmount != null ? "LKR " + String.format("%,.2f", emiAmount) : "LKR 0.00";
    }
    
    public String getFormattedRemainingBalance() {
        return remainingBalance != null ? "LKR " + String.format("%,.2f", remainingBalance) : "LKR 0.00";
    }
    
    public String getFormattedTotalInterest() {
        return totalInterest != null ? "LKR " + String.format("%,.2f", totalInterest) : "LKR 0.00";
    }
    
    public String getFormattedInterestRate() {
        return interestRate != null ? interestRate + "% per annum" : "N/A";
    }
    
    public String getFormattedTenure() {
        if (tenureMonths == null) return "N/A";
        if (tenureMonths < 12) {
            return tenureMonths + " months";
        } else {
            int years = tenureMonths / 12;
            int months = tenureMonths % 12;
            if (months == 0) {
                return years + " years";
            } else {
                return years + " years " + months + " months";
            }
        }
    }
    
    public String getLoanTypeDisplayName() {
        return loanType != null ? loanType.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    // Business logic methods
    public boolean isPending() {
        return LoanStatus.PENDING.equals(status);
    }
    
    public boolean isApproved() {
        return LoanStatus.APPROVED.equals(status);
    }
    
    public boolean isActive() {
        return LoanStatus.ACTIVE.equals(status);
    }
    
    public boolean isCompleted() {
        return LoanStatus.COMPLETED.equals(status);
    }
    
    public boolean isRejected() {
        return LoanStatus.REJECTED.equals(status);
    }
    
    public boolean canBeDisbursed() {
        return isApproved();
    }
    
    public boolean requiresPayments() {
        return isActive();
    }
    
    // Calculate completion percentage
    public BigDecimal getCompletionPercentage() {
        if (principalAmount == null || remainingBalance == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal paidAmount = principalAmount.subtract(remainingBalance);
        return paidAmount.divide(principalAmount, 4, java.math.RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
    }
    
    public String getFormattedCompletionPercentage() {
        return String.format("%.1f%%", getCompletionPercentage());
    }
    
    // Calculate remaining EMIs
    public Integer getRemainingEmis() {
        if (tenureMonths == null || paymentsMade == null) {
            return null;
        }
        return Math.max(0, tenureMonths - paymentsMade);
    }
    
    // Payment progress
    public String getPaymentProgress() {
        if (paymentsMade == null || tenureMonths == null) {
            return "0/0";
        }
        return paymentsMade + "/" + tenureMonths;
    }
    
    // Days since application
    public long getDaysSinceApplication() {
        if (createdAt == null) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(createdAt.toLocalDate(), LocalDate.now());
    }
    
    // Days until next EMI
    public long getDaysUntilNextEmi() {
        if (nextEmiDate == null) return -1;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), nextEmiDate);
    }
    
    public boolean isEmiDue() {
        return isActive() && nextEmiDate != null && !nextEmiDate.isAfter(LocalDate.now());
    }
    
    public boolean isEmiOverdue() {
        return isActive() && nextEmiDate != null && nextEmiDate.isBefore(LocalDate.now());
    }
    
    // Total amount payable
    public BigDecimal getTotalPayableAmount() {
        if (emiAmount == null || tenureMonths == null) {
            return null;
        }
        return emiAmount.multiply(BigDecimal.valueOf(tenureMonths));
    }
    
    public String getFormattedTotalPayableAmount() {
        BigDecimal total = getTotalPayableAmount();
        return total != null ? "LKR " + String.format("%,.2f", total) : "LKR 0.00";
    }
    
    // Amount paid so far
    public BigDecimal getTotalAmountPaid() {
        if (principalAmount == null || remainingBalance == null) {
            return BigDecimal.ZERO;
        }
        return principalAmount.subtract(remainingBalance);
    }
    
    public String getFormattedTotalAmountPaid() {
        return "LKR " + String.format("%,.2f", getTotalAmountPaid());
    }
    
    // Loan summary for display
    public String getLoanSummary() {
        return String.format("%s - %s (%s remaining)", 
            getLoanTypeDisplayName(), 
            getFormattedPrincipalAmount(), 
            getFormattedRemainingBalance());
    }
    
    // Status color for UI (useful for frontend)
    public String getStatusColor() {
        if (status == null) return "gray";
        switch (status) {
            case PENDING: return "orange";
            case APPROVED: return "blue";
            case ACTIVE: return "green";
            case COMPLETED: return "gray";
            case REJECTED: return "red";
            case DEFAULTED: return "red";
            default: return "gray";
        }
    }
    
    // Priority level for sorting/display
    public int getDisplayPriority() {
        if (status == null) return 0;
        switch (status) {
            case ACTIVE: return 5;
            case PENDING: return 4;
            case APPROVED: return 3;
            case COMPLETED: return 2;
            case REJECTED: return 1;
            case DEFAULTED: return 1;
            default: return 0;
        }
    }
}