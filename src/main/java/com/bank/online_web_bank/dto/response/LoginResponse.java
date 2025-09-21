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
 * LoginResponse - Session-based login response DTO
 * Based on User entity with HTTP session information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {
    
    // Basic user information
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private UserRole role;
    private UserStatus status;
    
    // Session information (HTTP sessions)
    private String sessionId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sessionExpiresAt;
    
    // Security flags
    private Boolean twoFactorEnabled;
    private Boolean requiresPasswordChange;
    
    // Session management
    private Integer sessionTimeoutMinutes;
    private Boolean rememberMe;
    
    // Add this constructor if it doesn't exist
    public LoginResponse(String sessionId, Long userId, String email) {
    this.sessionId = sessionId;
    this.userId = userId;
    this.email = email;
    }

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
