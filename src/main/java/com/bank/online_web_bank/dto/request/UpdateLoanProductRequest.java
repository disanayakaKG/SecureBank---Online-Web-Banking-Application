package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * UpdateLoanProductRequest - DTO for updating existing loan products
 * University Level Implementation with partial update support
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLoanProductRequest {
    
    @Size(min = 5, max = 100, message = "Product name must be between 5 and 100 characters")
    private String productName;
    
    @DecimalMin(value = "1.0", message = "Interest rate must be at least 1%")
    @DecimalMax(value = "50.0", message = "Interest rate cannot exceed 50%")
    private BigDecimal interestRate;
    
    @DecimalMin(value = "1.0", message = "Minimum interest rate must be at least 1%")
    private BigDecimal minInterestRate;
    
    @DecimalMax(value = "50.0", message = "Maximum interest rate cannot exceed 50%")
    private BigDecimal maxInterestRate;
    
    @DecimalMin(value = "10000.0", message = "Minimum amount must be at least LKR 10,000")
    private BigDecimal minAmount;
    
    @DecimalMin(value = "50000.0", message = "Maximum amount must be at least LKR 50,000")
    @DecimalMax(value = "50000000.0", message = "Maximum amount cannot exceed LKR 50,000,000")
    private BigDecimal maxAmount;
    
    @Min(value = 1, message = "Minimum tenure must be at least 1 month")
    private Integer minTenureMonths;
    
    @Min(value = 6, message = "Maximum tenure must be at least 6 months")
    @Max(value = 480, message = "Maximum tenure cannot exceed 40 years (480 months)")
    private Integer maxTenureMonths;
    
    @DecimalMin(value = "0.0", message = "Processing fee cannot be negative")
    private BigDecimal processingFee;
    
    private Boolean isActive;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    // Validation helper methods
    public boolean hasAnyUpdate() {
        return productName != null || interestRate != null || minInterestRate != null ||
               maxInterestRate != null || minAmount != null || maxAmount != null ||
               minTenureMonths != null || maxTenureMonths != null || processingFee != null ||
               isActive != null || description != null;
    }
    
    public boolean hasAmountUpdate() {
        return minAmount != null || maxAmount != null;
    }
    
    public boolean hasTenureUpdate() {
        return minTenureMonths != null || maxTenureMonths != null;
    }
    
    public boolean hasInterestRateUpdate() {
        return interestRate != null || minInterestRate != null || maxInterestRate != null;
    }
    
    public boolean isValidAmountRange() {
        if (hasAmountUpdate() && minAmount != null && maxAmount != null) {
            return minAmount.compareTo(maxAmount) <= 0;
        }
        return true; // Valid if not both are being updated
    }
    
    public boolean isValidTenureRange() {
        if (hasTenureUpdate() && minTenureMonths != null && maxTenureMonths != null) {
            return minTenureMonths <= maxTenureMonths;
        }
        return true; // Valid if not both are being updated
    }
    
    public boolean isValidInterestRateRange() {
        if (hasInterestRateUpdate()) {
            if (minInterestRate != null && maxInterestRate != null) {
                boolean rangeValid = minInterestRate.compareTo(maxInterestRate) <= 0;
                if (interestRate != null) {
                    rangeValid = rangeValid && 
                               interestRate.compareTo(minInterestRate) >= 0 &&
                               interestRate.compareTo(maxInterestRate) <= 0;
                }
                return rangeValid;
            }
        }
        return true; // Valid if ranges not being updated together
    }
}
