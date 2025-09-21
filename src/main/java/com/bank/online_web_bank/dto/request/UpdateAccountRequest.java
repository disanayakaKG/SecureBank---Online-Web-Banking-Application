package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * UpdateAccountRequest - DTO for account update requests
 * University Level Implementation following existing DTO patterns
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccountRequest {
    
    @Size(max = 200, message = "Account holder name cannot exceed 200 characters")
    private String accountHolderName;
    
    @Size(max = 200, message = "Joint account holder name cannot exceed 200 characters")
    private String jointAccountHolderName;
    
    @Size(max = 20, message = "Contact number cannot exceed 20 characters")
    @Pattern(regexp = "^(\\+94|0)?[0-9]{9}$", message = "Invalid Sri Lankan phone number format")
    private String contactNumber;
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String emailAddress;
    
    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;
    
    @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
    private String remarks;
    
    // Validation helper methods
    public boolean hasAccountHolderName() {
        return accountHolderName != null && !accountHolderName.trim().isEmpty();
    }
    
    public boolean hasJointAccountHolderName() {
        return jointAccountHolderName != null && !jointAccountHolderName.trim().isEmpty();
    }
    
    public boolean hasContactNumber() {
        return contactNumber != null && !contactNumber.trim().isEmpty();
    }
    
    public boolean hasEmailAddress() {
        return emailAddress != null && !emailAddress.trim().isEmpty();
    }
    
    public boolean hasAddress() {
        return address != null && !address.trim().isEmpty();
    }
    
    public boolean hasRemarks() {
        return remarks != null && !remarks.trim().isEmpty();
    }
    
    public String getFormattedContactNumber() {
        if (!hasContactNumber()) return null;
        return contactNumber.startsWith("+94") ? contactNumber : "+94" + contactNumber.replaceFirst("^0", "");
    }
    
    public boolean hasAnyUpdate() {
        return hasAccountHolderName() || hasJointAccountHolderName() || 
               hasContactNumber() || hasEmailAddress() || 
               hasAddress() || hasRemarks();
    }
}