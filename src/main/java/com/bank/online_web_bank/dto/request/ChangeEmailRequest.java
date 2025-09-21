package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * ChangeEmailRequest - Secure email change with verification
 * Separate from profile update due to security requirements
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeEmailRequest {
    
    @NotBlank(message = "Current password is required for email change")
    private String currentPassword;
    
    @NotBlank(message = "New email is required")
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String newEmail;
    
    @NotBlank(message = "Please confirm your new email")
    @Email(message = "Invalid email format")
    private String confirmNewEmail;
    
    // Business validation
    public boolean emailsMatch() {
        return newEmail != null && newEmail.equals(confirmNewEmail);
    }
}
