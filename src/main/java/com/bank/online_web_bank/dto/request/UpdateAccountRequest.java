package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * UpdateAccountRequest - DTO for updating account information
 * University Level Implementation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccountRequest {
    
    @Size(max = 20, message = "Contact number cannot exceed 20 characters")
    private String contactNumber;
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String emailAddress;
    
    @Size(max = 50, message = "Preferred branch cannot exceed 50 characters")
    private String preferredBranch;
    
    // Alert preferences
    private Boolean smsAlerts;
    private Boolean emailAlerts;
    private Boolean onlineAccess;
    
    // Joint account holder updates (if applicable)
    @Size(max = 100, message = "Joint account holder name cannot exceed 100 characters")
    private String jointAccountHolderName;
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Joint holder email cannot exceed 100 characters")
    private String jointHolderEmail;
    
    @Size(max = 20, message = "Joint holder phone cannot exceed 20 characters")
    private String jointHolderPhone;
    
    @Size(max = 500, message = "Update reason cannot exceed 500 characters")
    private String updateReason;
    
    // Validation helper methods
    public boolean hasContactUpdate() {
        return contactNumber != null && !contactNumber.trim().isEmpty();
    }
    
    public boolean hasEmailUpdate() {
        return emailAddress != null && !emailAddress.trim().isEmpty();
    }
    
    public boolean hasBranchUpdate() {
        return preferredBranch != null && !preferredBranch.trim().isEmpty();
    }
    
    public boolean hasAlertPreferenceUpdate() {
        return smsAlerts != null || emailAlerts != null || onlineAccess != null;
    }
    
    public boolean hasJointHolderUpdate() {
        return (jointAccountHolderName != null && !jointAccountHolderName.trim().isEmpty()) ||
               (jointHolderEmail != null && !jointHolderEmail.trim().isEmpty()) ||
               (jointHolderPhone != null && !jointHolderPhone.trim().isEmpty());
    }
    
    public boolean hasUpdateReason() {
        return updateReason != null && !updateReason.trim().isEmpty();
    }
    
    public boolean hasAnyUpdate() {
        return hasContactUpdate() || hasEmailUpdate() || hasBranchUpdate() || 
               hasAlertPreferenceUpdate() || hasJointHolderUpdate();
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
}