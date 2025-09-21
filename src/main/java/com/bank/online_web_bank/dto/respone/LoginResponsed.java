package com.bank.online_web_bank.dto.respone;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.UserStatus;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponsed {
    
    // Basic user information
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private UserRole role;
    private UserStatus status;
    
    // Session information
    private String sessionId;
    private String token; // JWT token if using JWT
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginTime;
    
    // Security flags
    private Boolean twoFactorEnabled;
    private Boolean requiresPasswordChange;
    
    // Helper methods for display
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public String getRoleDisplayName() {
        return role != null ? role.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    public boolean isStaff() {
        return role != null && role.isStaff();
    }
    
    public boolean isCustomer() {
        return role != null && role.isCustomer();
    }
    
    public boolean isActive() {
        return status != null && status.isActive();
    }
}
