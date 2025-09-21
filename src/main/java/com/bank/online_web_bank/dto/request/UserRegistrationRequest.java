package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.UserRole;

import jakarta.validation.constraints.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationRequest {
    
    // Basic personal information - matches User entity exactly
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "First name can only contain letters, spaces, dots, hyphens and apostrophes")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "Last name can only contain letters, spaces, dots, hyphens and apostrophes")
    private String lastName;
    
    // Email - matches User entity email field
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;
    
    // Password - matches User entity password field
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$", 
             message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character")
    private String password;
    
    // NIC/Passport - matches User entity nicPassport field with Sri Lankan validation
    @NotBlank(message = "NIC/Passport is required")
    @Size(max = 20, message = "NIC/Passport cannot exceed 20 characters")
    @Pattern(regexp = "^[0-9]{9}[vVxX]$|^[0-9]{12}$|^[A-Z][0-9]{7}$", 
             message = "Invalid NIC/Passport format. Use old NIC (123456789V), new NIC (123456789012), or Passport (A1234567)")
    private String nicPassport;
    
    // Phone number - matches User entity phoneNumber field with Sri Lankan validation
    @Pattern(regexp = "^(\\+94|0)?[1-9][0-9]{8}$", 
             message = "Invalid Sri Lankan phone number format")
    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phoneNumber; // Optional field
    
    // Address - matches User entity address field
    @Size(max = 1000, message = "Address cannot exceed 1000 characters")
    private String address; // Optional field
    
    // Role - for staff registration by admin (matches User entity role field)
    private UserRole role; // Optional - defaults to CUSTOMER if not provided
    
    // Security preferences
    @Builder.Default
    private Boolean twoFactorEnabled = false; // Optional - matches User entity twoFactorEnabled field
    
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
    
    public boolean isValidSriLankanNIC() {
        if (nicPassport == null) return false;
        
        String nic = nicPassport.trim().toUpperCase();
        // Old NIC format: 123456789V or 123456789X
        if (nic.matches("^[0-9]{9}[VX]$")) return true;
        // New NIC format: 123456789012 (12 digits)
        if (nic.matches("^[0-9]{12}$")) return true;
        // Passport format: A1234567
        if (nic.matches("^[A-Z][0-9]{7}$")) return true;
        
        return false;
    }
    
    public boolean isPassport() {
        return nicPassport != null && nicPassport.matches("^[A-Z][0-9]{7}$");
    }
    
    public boolean isNIC() {
        if (nicPassport == null) return false;
        return nicPassport.matches("^[0-9]{9}[vVxX]$") || nicPassport.matches("^[0-9]{12}$");
    }
    
    public boolean hasValidNameFormat() {
        return firstName != null && lastName != null &&
               firstName.matches("^[a-zA-Z\\s.'-]+$") && 
               lastName.matches("^[a-zA-Z\\s.'-]+$");
    }
    
    public boolean isStaffRegistration() {
        return role != null && role != UserRole.CUSTOMER;
    }
    
    public boolean isCustomerRegistration() {
        return role == null || role == UserRole.CUSTOMER;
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
        
        String trimmedAddress = address.trim();
        return trimmedAddress.length() >= 10 && 
               trimmedAddress.matches(".*[a-zA-Z].*"); // Must contain at least one letter
    }
    
    // Business validation for banking requirements
    public boolean meetsMinimumRequirements() {
        return hasValidNameFormat() && 
               isValidSriLankanNIC() && 
               (phoneNumber == null || isValidSriLankanPhone()) &&
               (address == null || hasValidAddressFormat());
    }
}