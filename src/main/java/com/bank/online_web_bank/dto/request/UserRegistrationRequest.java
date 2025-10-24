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
    
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;
    
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String password;
    
    @NotBlank(message = "NIC/Passport number is required")
    @Size(min = 9, max = 20, message = "NIC/Passport must be between 9 and 20 characters")
    private String nicPassport;
    
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number format")
    private String phoneNumber;
    
    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;
    
    private UserRole role;
    private Boolean twoFactorEnabled;
    private com.bank.online_web_bank.enums.UserStatus status;
    
    // Business validation methods
    public String getNormalizedPhoneNumber() {
        if (phoneNumber == null) return null;
        return phoneNumber.startsWith("+94") ? phoneNumber : "+94" + phoneNumber;
    }
    
    public boolean hasValidNameFormat() {
        return firstName != null && lastName != null && 
               firstName.trim().length() > 0 && lastName.trim().length() > 0;
    }
    
    public boolean isValidForSriLankanBanking() {
        return nicPassport != null && 
               (nicPassport.matches("^[0-9]{9}[vVxX]$") || nicPassport.matches("^[0-9]{12}$"));
    }
    
    public boolean hasValidDebtToIncomeRatio() {
        return true; // Implement as needed
    }
    
    public boolean isHighValueLoan() {
        return false; // Implement as needed
    }
    
    public boolean isLongTermLoan() {
        return false; // Implement as needed
    }
    
    public boolean needsSpecialApproval() {
        return false; // Implement as needed
    }
}