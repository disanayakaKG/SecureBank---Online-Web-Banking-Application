package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;

import java.time.LocalDateTime;

/**
 * UserResponse - Comprehensive DTO for User entity responses
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {
    
    // Basic user information
    private Long userId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String nicPassport;
    private String phoneNumber;
    private String address;
    
    // Role and status information
    private UserRole role;
    private String roleDisplayName;
    private UserStatus status;
    private String statusDisplayName;
    
    // Security information
    private Boolean twoFactorEnabled;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    // Computed fields
    private Boolean isActive;
    private Boolean isStaff;
    private Boolean isCustomer;
    
    // Helper methods for display
    public String getInitials() {
        String firstInitial = (firstName != null && !firstName.isEmpty()) ? 
                             firstName.substring(0, 1).toUpperCase() : "";
        String lastInitial = (lastName != null && !lastName.isEmpty()) ? 
                            lastName.substring(0, 1).toUpperCase() : "";
        return firstInitial + lastInitial;
    }
    
    public String getDisplayName() {
        return fullName + " (" + email + ")";
    }
    
    public String getShortDisplayName() {
        return fullName + " <" + email + ">";
    }
    
    public boolean hasPhoneNumber() {
        return phoneNumber != null && !phoneNumber.trim().isEmpty();
    }
    
    public boolean hasAddress() {
        return address != null && !address.trim().isEmpty();
    }
    
    public String getFormattedPhoneNumber() {
        if (!hasPhoneNumber()) return "Not provided";
        return phoneNumber.startsWith("+94") ? phoneNumber : "+94" + phoneNumber;
    }
}
