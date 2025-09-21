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

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanSummaryResponse {
    
    // Basic loan information
    private Long loanId;
    private String loanNumber;
    private LoanType loanType;
    private LoanStatus status;
    
    // Key financial information
    private BigDecimal principalAmount;
    private BigDecimal remainingBalance;
    private BigDecimal emiAmount;
    
    // Payment tracking
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate nextEmiDate;
    private Integer paymentsMade;
    private Integer totalTenure;
    
    // Status indicators
    private Boolean isOverdue;
    private BigDecimal completionPercentage;
    
    // Helper methods for display
    public String getFormattedPrincipalAmount() {
        return principalAmount != null ? "LKR " + String.format("%,.2f", principalAmount) : "LKR 0.00";
    }
    
    public String getFormattedRemainingBalance() {
        return remainingBalance != null ? "LKR " + String.format("%,.2f", remainingBalance) : "LKR 0.00";
    }
    
    public String getFormattedEmiAmount() {
        return emiAmount != null ? "LKR " + String.format("%,.2f", emiAmount) : "LKR 0.00";
    }
    
    public String getLoanTypeDisplayName() {
        return loanType != null ? loanType.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    public String getPaymentProgress() {
        if (paymentsMade == null || totalTenure == null) {
            return "0/0";
        }
        return paymentsMade + "/" + totalTenure;
    }
    
    public String getFormattedCompletionPercentage() {
        return completionPercentage != null ? String.format("%.1f%%", completionPercentage) : "0.0%";
    }
    
    public Integer getRemainingEmis() {
        if (totalTenure == null || paymentsMade == null) {
            return null;
        }
        return Math.max(0, totalTenure - paymentsMade);
    }
    
    public long getDaysUntilNextEmi() {
        if (nextEmiDate == null) return -1;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), nextEmiDate);
    }
    
    public boolean isEmiDue() {
        return status != null && status.isActive() && nextEmiDate != null && !nextEmiDate.isAfter(LocalDate.now());
    }
    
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
    
    // Summary for quick display
    public String getLoanSummary() {
        return String.format("%s - %s (%s remaining)", 
            getLoanTypeDisplayName(), 
            getFormattedPrincipalAmount(), 
            getFormattedRemainingBalance());
    }
}
