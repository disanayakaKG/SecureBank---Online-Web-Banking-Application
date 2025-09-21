package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    
    // Basic personal information (safe to update) - matches User entity
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "First name can only contain letters, spaces, dots, hyphens and apostrophes")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "Last name can only contain letters, spaces, dots, hyphens and apostrophes")
    private String lastName;
    
    // Contact information (immediate update allowed) - matches User entity phoneNumber field
    @Pattern(regexp = "^(\\+94|0)?[1-9][0-9]{8}$", message = "Invalid Sri Lankan phone number format")
    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phoneNumber; // Optional field, can be null
    
    // Address information (immediate update allowed) - matches User entity address field
    @Size(max = 1000, message = "Address cannot exceed 1000 characters")
    private String address; // Optional field, can be null
    
    // Security preferences (user-controlled) - matches User entity twoFactorEnabled field
    private Boolean twoFactorEnabled; // Optional field, can be null to keep current setting
    
    // Additional profile preferences for Sri Lankan banking
    @Size(max = 10, message = "Language preference cannot exceed 10 characters")
    @Pattern(regexp = "^(EN|SI|TA)$", message = "Language preference must be EN, SI, or TA")
    private String languagePreference; // EN, SI, TA for Sri Lankan banking
    
    @Size(max = 20, message = "Preferred contact method cannot exceed 20 characters")
    @Pattern(regexp = "^(EMAIL|PHONE|SMS)$", message = "Preferred contact method must be EMAIL, PHONE, or SMS")
    private String preferredContactMethod; // EMAIL, PHONE, SMS
    
    // Marketing and notification preferences
    private Boolean emailNotifications; // Optional - receive email notifications
    private Boolean smsNotifications; // Optional - receive SMS notifications
    private Boolean marketingEmails; // Optional - receive marketing communications
    
    // Validation helper methods
    public boolean hasPhoneNumber() {
        return phoneNumber != null && !phoneNumber.trim().isEmpty();
    }
    
    public boolean hasAddress() {
        return address != null && !address.trim().isEmpty();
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
    
    public boolean hasLanguagePreference() {
        return languagePreference != null && !languagePreference.trim().isEmpty();
    }
    
    public boolean hasContactMethodPreference() {
        return preferredContactMethod != null && !preferredContactMethod.trim().isEmpty();
    }
    
    // Business validation methods
    public boolean hasValidNameFormat() {
        return firstName != null && lastName != null &&
               firstName.matches("^[a-zA-Z\\s.'-]+$") && 
               lastName.matches("^[a-zA-Z\\s.'-]+$");
    }
    
    public boolean isSecuritySettingChanged() {
        return twoFactorEnabled != null;
    }
    
    public boolean hasNotificationPreferences() {
        return emailNotifications != null || smsNotifications != null || marketingEmails != null;
    }
    
    // Helper method to check if any core User entity field is being updated
    public boolean hasUserEntityUpdates() {
        return hasValidNameFormat() || hasPhoneNumber() || hasAddress() || isSecuritySettingChanged();
    }
    
    // Method to validate Sri Lankan specific requirements
    public boolean isValidForSriLankanBanking() {
        // Ensure valid phone format if provided
        if (hasPhoneNumber() && !isValidSriLankanPhone()) {
            return false;
        }
        
        // Ensure valid language preference for Sri Lankan context
        if (hasLanguagePreference() && !languagePreference.matches("^(EN|SI|TA)$")) {
            return false;
        }
        
        return true;
    }
    
    // Helper to get formatted full name
    public String getFormattedFullName() {
        if (firstName == null || lastName == null) {
            return null;
        }
        return firstName.trim() + " " + lastName.trim();
    }
    
    // Validation for address format (Sri Lankan context)
    public boolean hasValidAddressFormat() {
        if (!hasAddress()) return true; // Optional field
        
        // Basic validation - address should not be too short or contain only special characters
        String trimmedAddress = address.trim();
        return trimmedAddress.length() >= 10 && 
               trimmedAddress.matches(".*[a-zA-Z].*"); // Must contain at least one letter
    }
}
