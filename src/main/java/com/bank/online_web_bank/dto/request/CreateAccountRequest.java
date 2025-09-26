package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.AccountType;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * CreateAccountRequest - DTO for creating new bank accounts
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {
    
    @NotNull(message = "Account type is required")
    private AccountType accountType;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "Initial deposit must be greater than zero")
    @Digits(integer = 15, fraction = 2, message = "Invalid amount format")
    private BigDecimal initialDeposit;
    
    // Joint account information
    private Boolean isJointAccount;
    
    @Size(max = 100, message = "Joint account holder name cannot exceed 100 characters")
    private String jointAccountHolderName;
    
    @Size(max = 20, message = "Joint holder NIC cannot exceed 20 characters")
    private String jointHolderNic;
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String jointHolderEmail;
    
    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String jointHolderPhone;
    
    // Contact preferences
    @Size(max = 20, message = "Contact number cannot exceed 20 characters")
    private String contactNumber;
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String emailAddress;
    
    // Account preferences
    @Size(max = 50, message = "Preferred branch cannot exceed 50 characters")
    private String preferredBranch;
    
    private Boolean smsAlerts;
    private Boolean emailAlerts;
    private Boolean onlineAccess;
    
    // Validation helper methods
    public boolean hasInitialDeposit() {
        return initialDeposit != null && initialDeposit.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public boolean isJointAccount() {
        return Boolean.TRUE.equals(isJointAccount);
    }
    
    public boolean hasValidJointHolderInfo() {
        if (!isJointAccount()) return true;
        
        return jointAccountHolderName != null && !jointAccountHolderName.trim().isEmpty() &&
               jointHolderNic != null && !jointHolderNic.trim().isEmpty();
    }
    
    public boolean hasContactInfo() {
        return (contactNumber != null && !contactNumber.trim().isEmpty()) ||
               (emailAddress != null && !emailAddress.trim().isEmpty());
    }
    
    public BigDecimal getMinimumRequiredDeposit() {
        if (accountType == null) return BigDecimal.ZERO;
        
        switch (accountType) {
            case SAVINGS: return new BigDecimal("500.00");
            case CURRENT: return new BigDecimal("1000.00");
            case FIXED_DEPOSIT: return new BigDecimal("10000.00");
            default: return new BigDecimal("500.00");
        }
    }
    
    public boolean meetsMinimumDeposit() {
        if (!hasInitialDeposit()) return false;
        return initialDeposit.compareTo(getMinimumRequiredDeposit()) >= 0;
    }
    
    public String getNormalizedPhone() {
        if (contactNumber == null) return null;
        String phone = contactNumber.trim().replaceAll("[^0-9+]", "");
        return phone.startsWith("+94") ? phone : "+94" + phone.replaceFirst("^0", "");
    }
    
    public String getNormalizedJointHolderPhone() {
        if (jointHolderPhone == null) return null;
        String phone = jointHolderPhone.trim().replaceAll("[^0-9+]", "");
        return phone.startsWith("+94") ? phone : "+94" + phone.replaceFirst("^0", "");
    }
    
    public boolean isSavingsAccount() {
        return accountType == AccountType.SAVINGS;
    }
    
    public boolean isCurrentAccount() {
        return accountType == AccountType.CURRENT;
    }
    
    public boolean isFixedDepositAccount() {
        return accountType == AccountType.FIXED_DEPOSIT;
    }
}