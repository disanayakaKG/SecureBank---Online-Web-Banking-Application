package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.BeneficiaryType;

import jakarta.validation.constraints.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddBeneficiaryRequest {
    
    @NotBlank(message = "Beneficiary name is required")
    @Size(min = 2, max = 100, message = "Beneficiary name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "Beneficiary name can only contain letters, spaces, dots, hyphens and apostrophes")
    private String beneficiaryName;
    
    @NotBlank(message = "Account number is required")
    @Size(min = 8, max = 20, message = "Account number must be between 8 and 20 characters")
    @Pattern(regexp = "^[0-9]+$", message = "Account number can only contain digits")
    private String beneficiaryAccountNumber;
    
    @NotBlank(message = "Bank name is required")
    @Size(min = 2, max = 100, message = "Bank name must be between 2 and 100 characters")
    private String bankName;
    
    @Size(max = 10, message = "Bank code cannot exceed 10 characters")
    private String bankCode;
    
    @Size(max = 100, message = "Branch name cannot exceed 100 characters")
    private String branchName;
    
    @NotNull(message = "Beneficiary type is required")
    private BeneficiaryType beneficiaryType;
    
    @Size(min = 2, max = 50, message = "Nickname must be between 2 and 50 characters if provided")
    private String nickname;
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;
    
    @Pattern(regexp = "^(\\+94|0)?[1-9][0-9]{8}$", 
             message = "Invalid Sri Lankan phone number format")
    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phoneNumber;
    
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
    
    // Validation helper methods
    public boolean hasPhoneNumber() {
        return phoneNumber != null && !phoneNumber.trim().isEmpty();
    }
    
    public boolean isValidSriLankanPhone() {
        if (!hasPhoneNumber()) return true; // Optional field
        return phoneNumber.matches("^(\\+94|0)?[1-9][0-9]{8}$");
    }
    
    public String getNormalizedPhoneNumber() {
        if (!hasPhoneNumber()) return null;
        
        String normalized = phoneNumber.replaceAll("\\s+", "");
        if (normalized.startsWith("0")) {
            return "+94" + normalized.substring(1);
        } else if (!normalized.startsWith("+94")) {
            return "+94" + normalized;
        }
        return normalized;
    }
    
    public boolean isValidForSriLankanBanking() {
        // Ensure valid phone format if provided
        if (hasPhoneNumber() && !isValidSriLankanPhone()) {
            return false;
        }
        
        // Basic account number validation for Sri Lankan banks
        if (beneficiaryAccountNumber != null && beneficiaryAccountNumber.length() < 8) {
            return false;
        }
        
        return true;
    }
    
    public boolean isHighValueBeneficiary() {
        // Business logic to determine if this is a high-value beneficiary
        // This could be based on bank name, account type, etc.
        return beneficiaryType == BeneficiaryType.INTERNATIONAL;
    }
    
    public boolean requiresAdditionalVerification() {
        return beneficiaryType != null && beneficiaryType.requiresAdditionalVerification();
    }
    
    public boolean hasTransferFee() {
        return beneficiaryType != null && beneficiaryType.hasTransferFee();
    }
    
    public String getDisplayName() {
        return nickname != null && !nickname.trim().isEmpty() ? nickname : beneficiaryName;
    }
}
