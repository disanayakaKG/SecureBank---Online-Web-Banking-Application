package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.LoanType;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplicationRequest {
    
    // Loan details
    @NotNull(message = "Loan type is required")
    private LoanType loanType; // HOME_LOAN, PERSONAL_LOAN, CAR_LOAN, etc.
    
    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "50000.0", message = "Minimum loan amount is LKR 50,000")
    @DecimalMax(value = "10000000.0", message = "Maximum loan amount is LKR 10,000,000")
    private BigDecimal loanAmount;
    
    @NotNull(message = "Tenure is required")
    @Min(value = 6, message = "Minimum tenure is 6 months")
    @Max(value = 360, message = "Maximum tenure is 30 years (360 months)")
    private Integer tenureInMonths;
    
    @NotBlank(message = "Purpose is required")
    @Size(min = 10, max = 500, message = "Purpose must be between 10 and 500 characters")
    private String purpose;
    
    // Financial information
    @NotNull(message = "Monthly income is required")
    @DecimalMin(value = "30000.0", message = "Minimum monthly income is LKR 30,000")
    private BigDecimal monthlyIncome;
    
    @NotBlank(message = "Employer name is required")
    @Size(max = 100, message = "Employer name cannot exceed 100 characters")
    private String employerName;
    
    @NotNull(message = "Years of employment is required")
    @DecimalMin(value = "0.5", message = "Minimum employment period is 6 months")
    @DecimalMax(value = "40.0", message = "Maximum employment period is 40 years")
    private BigDecimal yearsOfEmployment;
    
    // Optional financial details
    @DecimalMin(value = "0.0", message = "Annual income cannot be negative")
    private BigDecimal annualIncome;
    
    @DecimalMin(value = "0.0", message = "Existing EMI cannot be negative")
    @Builder.Default
    private BigDecimal existingEMI = BigDecimal.ZERO;
    
    @DecimalMin(value = "0.0", message = "Other income cannot be negative")
    @Builder.Default
    private BigDecimal otherIncome = BigDecimal.ZERO;
    
    // Collateral and guarantor information (for secured loans)
    @Size(max = 1000, message = "Collateral details cannot exceed 1000 characters")
    private String collateralDetails;
    
    @DecimalMin(value = "0.0", message = "Collateral value cannot be negative")
    private BigDecimal collateralValue;
    
    @Size(max = 100, message = "Guarantor name cannot exceed 100 characters")
    private String guarantorName;
    
    @Pattern(regexp = "^[0-9]{9}[vVxX]$|^[0-9]{12}$|^[A-Z][0-9]{7}$", 
             message = "Invalid NIC/Passport format")
    private String guarantorNIC;
    
    @Pattern(regexp = "^(\\+94|0)?[1-9][0-9]{8}$", 
             message = "Invalid Sri Lankan phone number format")
    private String guarantorPhone;
    
    // Contact and employment verification
    @Pattern(regexp = "^(\\+94|0)?[1-9][0-9]{8}$", 
             message = "Invalid Sri Lankan phone number format")
    private String workPhone;
    
    @Size(max = 200, message = "Work address cannot exceed 200 characters")
    private String workAddress;
    
    @Size(max = 50, message = "Designation cannot exceed 50 characters")
    private String designation;
    
    // Banking relationship
    @NotNull(message = "Account ID is required")
    private Long accountId; // Customer's account for loan disbursement
    
    @Pattern(regexp = "^(YES|NO)$", message = "Existing customer must be YES or NO")
    @Builder.Default
    private String existingCustomer = "YES";
    
    @DecimalMin(value = "0.0", message = "Relationship duration cannot be negative")
    private BigDecimal relationshipDurationYears;
    
    // Special considerations for Sri Lankan context
    @Size(max = 100, message = "District cannot exceed 100 characters")
    private String district; // For regional loan policies
    
    @Pattern(regexp = "^(SINHALA|TAMIL|ENGLISH)$", 
             message = "Preferred language must be SINHALA, TAMIL, or ENGLISH")
    @Builder.Default
    private String preferredLanguage = "ENGLISH";
    
    @Pattern(regexp = "^(RURAL|URBAN|SUBURBAN)$", 
             message = "Area type must be RURAL, URBAN, or SUBURBAN")
    private String areaType;
    
    // Additional documentation flags
    @Builder.Default
    private Boolean salarySlipsAvailable = false;
    
    @Builder.Default
    private Boolean bankStatementsAvailable = false;
    
    @Builder.Default
    private Boolean taxReturnsAvailable = false;
    
    @Builder.Default
    private Boolean propertyDocumentsAvailable = false;
    
    // Special requests
    @Size(max = 500, message = "Special requests cannot exceed 500 characters")
    private String specialRequests;
    
    @Pattern(regexp = "^(BRANCH|ONLINE|MOBILE)$", 
             message = "Application channel must be BRANCH, ONLINE, or MOBILE")
    @Builder.Default
    private String applicationChannel = "ONLINE";
    
    // Business validation methods
    public boolean isHighValueLoan() {
        return loanAmount != null && loanAmount.compareTo(new BigDecimal("2000000")) > 0;
    }
    
    public boolean isLongTermLoan() {
        return tenureInMonths != null && tenureInMonths > 240; // More than 20 years
    }
    
    public boolean requiresCollateral() {
        return loanType != null && (loanType.name().contains("HOME") || isHighValueLoan());
    }
    
    public BigDecimal calculateDebtToIncomeRatio() {
        if (monthlyIncome == null || monthlyIncome.equals(BigDecimal.ZERO)) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalEMI = existingEMI != null ? existingEMI : BigDecimal.ZERO;
        return totalEMI.divide(monthlyIncome, 4, java.math.RoundingMode.HALF_UP)
                      .multiply(new BigDecimal("100"));
    }
    
    public boolean hasValidDebtToIncomeRatio() {
        BigDecimal ratio = calculateDebtToIncomeRatio();
        return ratio.compareTo(new BigDecimal("50")) <= 0; // Maximum 50% DTI
    }
    
    public boolean isRuralApplicant() {
        return "RURAL".equals(areaType);
    }
    
    public boolean needsSpecialApproval() {
        return isHighValueLoan() || isLongTermLoan() || !hasValidDebtToIncomeRatio();
    }
    
    public BigDecimal calculateLoanToIncomeRatio() {
        if (annualIncome == null || annualIncome.equals(BigDecimal.ZERO)) {
            if (monthlyIncome == null) return BigDecimal.ZERO;
            annualIncome = monthlyIncome.multiply(new BigDecimal("12"));
        }
        return loanAmount.divide(annualIncome, 4, java.math.RoundingMode.HALF_UP);
    }
    
    public boolean hasValidLoanToIncomeRatio() {
        BigDecimal ratio = calculateLoanToIncomeRatio();
        return ratio.compareTo(new BigDecimal("5")) <= 0; // Maximum 5:1 LTI
    }

    public BigDecimal getPrincipalAmount() {
        return this.loanAmount;
    }

    public BigDecimal getInterestRate() {
        if (loanType == null) {
            return new BigDecimal("12.0"); // Default rate
        }
        
        BigDecimal baseRate = getBaseRateByLoanType();
        BigDecimal adjustedRate = baseRate;
        
        // Risk-based adjustments
        if (!hasValidDebtToIncomeRatio()) {
            adjustedRate = adjustedRate.add(new BigDecimal("1.5")); // +1.5% for high DTI
        }
        
        if (!hasValidLoanToIncomeRatio()) {
            adjustedRate = adjustedRate.add(new BigDecimal("1.0")); // +1.0% for high LTI
        }
        
        if (isHighValueLoan()) {
            adjustedRate = adjustedRate.subtract(new BigDecimal("0.5")); // -0.5% for high value loans
        }
        
        if (isRuralApplicant()) {
            adjustedRate = adjustedRate.subtract(new BigDecimal("0.25")); // -0.25% for rural areas
        }
        
        // Tenure-based adjustments
        if (tenureInMonths != null && tenureInMonths > 240) {
            adjustedRate = adjustedRate.add(new BigDecimal("0.5")); // +0.5% for long-term loans
        }
        
        // Ensure minimum rate
        BigDecimal minimumRate = new BigDecimal("8.0");
        return adjustedRate.max(minimumRate);
    }
    
    private BigDecimal getBaseRateByLoanType() {
        switch (loanType) {
            case HOME_LOAN:
                return new BigDecimal("9.5");
            case CAR_LOAN:
                return new BigDecimal("11.0");
            case PERSONAL_LOAN:
                return new BigDecimal("15.0");
            default:
                return new BigDecimal("12.0");
        }
    }
}
