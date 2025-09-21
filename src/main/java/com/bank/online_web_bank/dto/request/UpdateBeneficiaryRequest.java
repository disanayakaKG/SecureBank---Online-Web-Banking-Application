package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.BeneficiaryStatus;

import jakarta.validation.constraints.*;

/**
 * UpdateBeneficiaryRequest - DTO for updating existing beneficiaries
 * University Level Implementation with partial update support
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBeneficiaryRequest {
    
    @Size(min = 2, max = 100, message = "Beneficiary name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "Beneficiary name can only contain letters, spaces, dots, hyphens and apostrophes")
    private String beneficiaryName;
    
    @Size(min = 2, max = 100, message = "Bank name must be between 2 and 100 characters")
    private String bankName;
    
    @Size(max = 10, message = "Bank code cannot exceed 10 characters")
    private String bankCode;
    
    @Size(max = 100, message = "Branch name cannot exceed 100 characters")
    private String branchName;
    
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
    
    private BeneficiaryStatus status;
    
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
    
    public boolean hasAnyUpdate() {
        return beneficiaryName != null || bankName != null || bankCode != null || 
               branchName != null || nickname != null || email != null || 
               phoneNumber != null || notes != null || status != null;
    }
}
