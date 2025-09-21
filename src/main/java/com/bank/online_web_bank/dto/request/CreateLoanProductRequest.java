package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.LoanType;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * CreateLoanProductRequest - DTO for creating new loan products
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLoanProductRequest {
    
    @NotBlank(message = "Product code is required")
    @Size(min = 3, max = 20, message = "Product code must be between 3 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "Product code can only contain uppercase letters and numbers")
    private String productCode;
    
    @NotBlank(message = "Product name is required")
    @Size(min = 5, max = 100, message = "Product name must be between 5 and 100 characters")
    private String productName;
    
    @NotNull(message = "Loan type is required")
    private LoanType loanType;
    
    @NotNull(message = "Interest rate is required")
    @DecimalMin(value = "1.0", message = "Interest rate must be at least 1%")
    @DecimalMax(value = "50.0", message = "Interest rate cannot exceed 50%")
    private BigDecimal interestRate;
    
    @DecimalMin(value = "1.0", message = "Minimum interest rate must be at least 1%")
    private BigDecimal minInterestRate;
    
    @DecimalMax(value = "50.0", message = "Maximum interest rate cannot exceed 50%")
    private BigDecimal maxInterestRate;
    
    @NotNull(message = "Minimum amount is required")
    @DecimalMin(value = "10000.0", message = "Minimum amount must be at least LKR 10,000")
    private BigDecimal minAmount;
    
    @NotNull(message = "Maximum amount is required")
    @DecimalMin(value = "50000.0", message = "Maximum amount must be at least LKR 50,000")
    @DecimalMax(value = "50000000.0", message = "Maximum amount cannot exceed LKR 50,000,000")
    private BigDecimal maxAmount;
    
    @NotNull(message = "Minimum tenure is required")
    @Min(value = 1, message = "Minimum tenure must be at least 1 month")
    private Integer minTenureMonths;
    
    @NotNull(message = "Maximum tenure is required")
    @Min(value = 6, message = "Maximum tenure must be at least 6 months")
    @Max(value = 480, message = "Maximum tenure cannot exceed 40 years (480 months)")
    private Integer maxTenureMonths;
    
    @DecimalMin(value = "0.0", message = "Processing fee cannot be negative")
    @Builder.Default
    private BigDecimal processingFee = BigDecimal.ZERO;
    
    @Builder.Default
    private Boolean isActive = true;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    // Validation helper methods
    public boolean hasValidAmountRange() {
        return minAmount != null && maxAmount != null && minAmount.compareTo(maxAmount) <= 0;
    }
    
    public boolean hasValidTenureRange() {
        return minTenureMonths != null && maxTenureMonths != null && minTenureMonths <= maxTenureMonths;
    }
    
    public boolean hasValidInterestRateRange() {
        if (minInterestRate != null && maxInterestRate != null) {
            return minInterestRate.compareTo(maxInterestRate) <= 0 &&
                   interestRate.compareTo(minInterestRate) >= 0 &&
                   interestRate.compareTo(maxInterestRate) <= 0;
        }
        return true; // If ranges not specified, current rate is valid
    }
    
    public boolean isValidForLoanType() {
        if (loanType == null) return false;
        
        // Check if the configured limits align with loan type standards
        return minAmount.compareTo(loanType.getMinimumAmount()) >= 0 &&
               maxTenureMonths <= loanType.getMaxTenureMonths();
    }
    
    public String getFormattedInterestRate() {
        return interestRate != null ? interestRate + "% per annum" : "N/A";
    }
    
    public String getFormattedAmountRange() {
        return "LKR " + String.format("%,.2f", minAmount) + " - LKR " + String.format("%,.2f", maxAmount);
    }
    
    public String getFormattedTenureRange() {
        String minTenure = minTenureMonths < 12 ? minTenureMonths + " months" : (minTenureMonths / 12) + " years";
        String maxTenure = maxTenureMonths < 12 ? maxTenureMonths + " months" : (maxTenureMonths / 12) + " years";
        return minTenure + " to " + maxTenure;
    }
}
