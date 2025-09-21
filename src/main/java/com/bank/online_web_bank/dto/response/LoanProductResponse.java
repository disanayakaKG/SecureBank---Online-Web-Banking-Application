package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.LoanType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanProductResponse {
    
    // Basic product information - matches LoanProduct entity
    private Long productId;
    private String productCode;
    private String productName;
    private LoanType loanType;
    
    // Interest rate information
    private BigDecimal currentInterestRate;
    private BigDecimal minInterestRate;
    private BigDecimal maxInterestRate;
    
    // Amount limits
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    
    // Tenure information
    private Integer minTenureMonths;
    private Integer maxTenureMonths;
    
    // Fees and charges
    private BigDecimal processingFee;
    
    // Status and availability
    private Boolean isActive;
    
    // Product details
    private String description;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    // Business logic fields
    private Boolean isPopular; // Based on application volume
    private String eligibilityCriteria;
    
    // Sri Lankan banking specific fields
    private String regulatoryNotes;
    private Boolean availableForOnlineApplication;
    
    // Helper methods for display formatting
    public String getFormattedInterestRate() {
        if (currentInterestRate == null) return "N/A";
        return currentInterestRate + "% per annum";
    }
    
    public String getFormattedMinAmount() {
        if (minAmount == null) return "N/A";
        return "LKR " + String.format("%,.2f", minAmount);
    }
    
    public String getFormattedMaxAmount() {
        if (maxAmount == null) return "N/A";
        return "LKR " + String.format("%,.2f", maxAmount);
    }
    
    public String getAmountRange() {
        return getFormattedMinAmount() + " - " + getFormattedMaxAmount();
    }
    
    public String getFormattedMinTenure() {
        if (minTenureMonths == null) return "N/A";
        if (minTenureMonths < 12) {
            return minTenureMonths + " months";
        } else {
            return (minTenureMonths / 12) + " years";
        }
    }
    
    public String getFormattedMaxTenure() {
        if (maxTenureMonths == null) return "N/A";
        if (maxTenureMonths < 12) {
            return maxTenureMonths + " months";
        } else {
            return (maxTenureMonths / 12) + " years";
        }
    }
    
    public String getTenureRange() {
        return getFormattedMinTenure() + " to " + getFormattedMaxTenure();
    }
    
    public String getFormattedProcessingFee() {
        if (processingFee == null || processingFee.equals(BigDecimal.ZERO)) {
            return "No processing fee";
        }
        return "LKR " + String.format("%,.2f", processingFee);
    }
    
    public String getLoanTypeDisplayName() {
        return loanType != null ? loanType.getDisplayName() : "Unknown";
    }
    
    public String getStatus() {
        return Boolean.TRUE.equals(isActive) ? "Available" : "Discontinued";
    }
    
    public Boolean getIsSecuredLoan() {
        return loanType != null && loanType.isSecuredLoan();
    }
    
    public Boolean getRequiresCollateral() {
        return loanType != null && loanType.requiresCollateral();
    }
    
    // Business validation methods
    public boolean isValidAmount(BigDecimal amount) {
        if (amount == null || minAmount == null || maxAmount == null) {
            return false;
        }
        return amount.compareTo(minAmount) >= 0 && amount.compareTo(maxAmount) <= 0;
    }
    
    public boolean isValidTenure(Integer months) {
        if (months == null || minTenureMonths == null || maxTenureMonths == null) {
            return false;
        }
        return months >= minTenureMonths && months <= maxTenureMonths;
    }
    
    public boolean isAvailableForApplication() {
        return Boolean.TRUE.equals(isActive) && Boolean.TRUE.equals(availableForOnlineApplication);
    }
    
    // EMI calculation helper
    public BigDecimal calculateEMI(BigDecimal principal, Integer tenureMonths) {
        if (principal == null || tenureMonths == null || currentInterestRate == null) {
            return null;
        }
        
        if (currentInterestRate.equals(BigDecimal.ZERO)) {
            return principal.divide(BigDecimal.valueOf(tenureMonths), 2, java.math.RoundingMode.HALF_UP);
        }
        
        BigDecimal monthlyRate = currentInterestRate.divide(BigDecimal.valueOf(100 * 12), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal factor = monthlyRate.add(BigDecimal.ONE).pow(tenureMonths);
        
        BigDecimal emi = principal.multiply(monthlyRate).multiply(factor)
                        .divide(factor.subtract(BigDecimal.ONE), 2, java.math.RoundingMode.HALF_UP);
        
        return emi;
    }
    
    // Total interest calculation
    public BigDecimal calculateTotalInterest(BigDecimal principal, Integer tenureMonths) {
        BigDecimal emi = calculateEMI(principal, tenureMonths);
        if (emi == null) return null;
        
        BigDecimal totalAmount = emi.multiply(BigDecimal.valueOf(tenureMonths));
        return totalAmount.subtract(principal);
    }
    
    // Product comparison helper
    public String getCompetitiveAdvantage() {
        StringBuilder advantage = new StringBuilder();
        
        if (processingFee != null && processingFee.equals(BigDecimal.ZERO)) {
            advantage.append("No processing fee. ");
        }
        
        if (currentInterestRate != null && currentInterestRate.compareTo(new BigDecimal("10")) < 0) {
            advantage.append("Competitive interest rate. ");
        }
        
        if (maxTenureMonths != null && maxTenureMonths >= 240) {
            advantage.append("Extended repayment period available. ");
        }
        
        return advantage.toString().trim();
    }
    
    // Sri Lankan banking specific methods
    public String getCurrency() {
        return "LKR";
    }
    
    public String getLocalizedProductName() {
        // Could be extended to support Sinhala/Tamil names
        return productName;
    }
    
    public boolean isEligibleForSriLankanResident() {
        // Business rule for Sri Lankan residents
        return true; // Default implementation
    }
}

