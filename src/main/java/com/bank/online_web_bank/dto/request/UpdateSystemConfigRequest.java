package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.ConfigStatus;

import jakarta.validation.constraints.*;

/**
 * UpdateSystemConfigRequest - DTO for updating system configurations
 * University Level Implementation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSystemConfigRequest {
    
    @NotBlank(message = "Configuration value is required")
    @Size(max = 500, message = "Configuration value cannot exceed 500 characters")
    private String configValue;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    @Size(max = 200, message = "Display name cannot exceed 200 characters")
    private String displayName;
    
    private ConfigStatus status;
    
    @Size(max = 500, message = "Update reason cannot exceed 500 characters")
    private String updateReason;
    
    private Boolean requiresApproval;
    
    // Validation helper methods
    public boolean hasValueUpdate() {
        return configValue != null && !configValue.trim().isEmpty();
    }
    
    public boolean hasDescriptionUpdate() {
        return description != null && !description.trim().isEmpty();
    }
    
    public boolean hasDisplayNameUpdate() {
        return displayName != null && !displayName.trim().isEmpty();
    }
    
    public boolean hasStatusUpdate() {
        return status != null;
    }
    
    public boolean hasUpdateReason() {
        return updateReason != null && !updateReason.trim().isEmpty();
    }
    
    public boolean isNumericValue() {
        if (configValue == null) return false;
        try {
            Double.parseDouble(configValue);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public boolean isBooleanValue() {
        return configValue != null && 
               ("true".equalsIgnoreCase(configValue) || "false".equalsIgnoreCase(configValue));
    }
    
    public boolean isActivatingConfig() {
        return status == ConfigStatus.ACTIVE;
    }
    
    public boolean isDeactivatingConfig() {
        return status == ConfigStatus.ARCHIVED;
    }
    
    public boolean needsApproval() {
        return Boolean.TRUE.equals(requiresApproval);
    }
    
    public boolean hasAnyUpdate() {
        return hasValueUpdate() || hasDescriptionUpdate() || hasDisplayNameUpdate() || hasStatusUpdate();
    }
}
