package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import com.bank.online_web_bank.enums.AccountType;

import java.math.BigDecimal;

/**
 * CreateAccountRequest - DTO for account creation requests
 * University Level Implementation following existing DTO patterns
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {
    
    @NotNull(message = "Account type is required")
    private AccountType accountType;
    
    @DecimalMin(value = "500.0", message = "Minimum initial deposit is 500.00 LKR")
    @Digits(integer = 10, fraction = 2, message = "Invalid amount format")
    private BigDecimal initialDeposit;
    
    @Size(max = 200, message = "Account holder name cannot exceed 200 characters")
    private String accountHolderName; // Override default if different from user name
    
    @Builder.Default
    private boolean isJointAccount = false;
    
    @Size(max = 200, message = "Joint account holder name cannot exceed 200 characters")
    private String jointAccountHolderName;
    
    @Size(max = 20, message = "Contact number cannot exceed 20 characters")
    @Pattern(regexp = "^(\\+94|0)?[0-9]{9}$", message = "Invalid Sri Lankan phone number format")
    private String contactNumber;
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String emailAddress;
    
    @Size(max = 500, message = "Purpose cannot exceed 500 characters")
    private String purpose; // Purpose of account opening
    
    @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
    private String remarks; // Any additional remarks
    
    // Validation helper methods
    public boolean hasJointAccountHolder() {
        return isJointAccount && jointAccountHolderName != null && !jointAccountHolderName.trim().isEmpty();
    }
    
    public boolean hasContactNumber() {
        return contactNumber != null && !contactNumber.trim().isEmpty();
    }
    
    public boolean hasEmailAddress() {
        return emailAddress != null && !emailAddress.trim().isEmpty();
    }
    
    public boolean hasInitialDeposit() {
        return initialDeposit != null && initialDeposit.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public String getFormattedContactNumber() {
        if (!hasContactNumber()) return null;
        return contactNumber.startsWith("+94") ? contactNumber : "+94" + contactNumber.replaceFirst("^0", "");
    }
}