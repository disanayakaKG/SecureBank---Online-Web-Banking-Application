package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.ConfigCategory;
import com.bank.online_web_bank.enums.ConfigStatus;
import com.bank.online_web_bank.enums.ConfigType;

import java.time.LocalDateTime;

/**
 * SystemConfigResponse - Comprehensive DTO for system configuration responses
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SystemConfigResponse {
    
    // Configuration identification
    private Long configId;
    private String configKey;
    private String configValue;
    private String oldValue;
    
    // Classification
    private ConfigType configType;
    private ConfigCategory category;
    private ConfigStatus status;
    
    // Display information
    private String displayName;
    private String description;
    
    // Metadata
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime effectiveDate;
    
    // Audit information
    private Long updatedById;
    private String updatedByName;
    private String updateReason;
    
    // Validation information
    private Boolean isValid;
    private String validationMessage;
    private String validationRules;
    
    // Helper methods for display
    public String getTypeDisplayName() {
        return configType != null ? configType.getDisplayName() : "Unknown";
    }
    
    public String getCategoryDisplayName() {
        return category != null ? category.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    public boolean isActive() {
        return status != null && status.isActive();
    }
    
    public boolean isPending() {
        return status != null && status.isPending();
    }
    
    public boolean isArchived() {
        return status != null && status.isArchived();
    }
    
    public boolean isDraft() {
        return status != null && status.isDraft();
    }
    
    public boolean isEditable() {
        return status != null && status.isEditable();
    }
    
    public boolean needsApproval() {
        return status != null && status.needsApproval();
    }
    
    public String getStatusColor() {
        if (status == null) return "gray";
        switch (status) {
            case ACTIVE: return "green";
            case PENDING: return "orange";
            case ARCHIVED: return "gray";
            case DRAFT: return "blue";
            case REJECTED: return "red";
            default: return "gray";
        }
    }
    
    public String getTypeIcon() {
        if (configType == null) return "settings";
        switch (configType) {
            case INTEREST_RATE: return "percent";
            case TRANSACTION_LIMIT: return "credit-card";
            case FEE_STRUCTURE: return "dollar-sign";
            case SECURITY_SETTING: return "shield";
            case NOTIFICATION_SETTING: return "bell";
            case SYSTEM_PARAMETER: return "server";
            case BUSINESS_RULE: return "book";
            case CURRENCY_SETTING: return "dollar-sign";
            case TIME_SETTING: return "clock";
            case VALIDATION_RULE: return "check-circle";
            default: return "settings";
        }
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
    
    public boolean isInterestRate() {
        return configKey != null && configKey.contains("INTEREST_RATE");
    }
    
    public boolean isTransactionLimit() {
        return configKey != null && configKey.contains("LIMIT");
    }
    
    public boolean isFeeConfiguration() {
        return configKey != null && configKey.contains("FEE");
    }
    
    public boolean isSecurityConfiguration() {
        return configType == ConfigType.SECURITY_SETTING || 
               (configKey != null && (configKey.contains("PASSWORD") || configKey.contains("SECURITY")));
    }
    
    public boolean isCriticalConfiguration() {
        return configType != null && configType.isCriticalSetting();
    }
    
    public boolean affectsCustomers() {
        return configType != null && configType.affectsCustomers();
    }
    
    public boolean hasChanged() {
        return oldValue != null && !oldValue.equals(configValue);
    }
    
    public String getFormattedValue() {
        if (configValue == null) return "Not set";
        
        if (isInterestRate() && isNumericValue()) {
            return configValue + "%";
        }
        
        if (isTransactionLimit() && isNumericValue()) {
            return "LKR " + String.format("%,.2f", Double.parseDouble(configValue));
        }
        
        if (isFeeConfiguration() && isNumericValue()) {
            return "LKR " + String.format("%,.2f", Double.parseDouble(configValue));
        }
        
        if (isBooleanValue()) {
            return Boolean.parseBoolean(configValue) ? "Enabled" : "Disabled";
        }
        
        return configValue;
    }
    
    public String getShortDescription() {
        if (description == null) return "";
        return description.length() > 100 ? description.substring(0, 97) + "..." : description;
    }
    
    public String getFormattedAge() {
        if (createdAt == null) return "Unknown";
        
        long hours = java.time.Duration.between(createdAt, LocalDateTime.now()).toHours();
        if (hours < 24) {
            return hours + " hours ago";
        } else {
            return (hours / 24) + " days ago";
        }
    }
    
    public String getFormattedLastUpdate() {
        if (updatedAt == null) return "Never updated";
        
        long hours = java.time.Duration.between(updatedAt, LocalDateTime.now()).toHours();
        if (hours < 1) {
            return "Just updated";
        } else if (hours < 24) {
            return hours + " hours ago";
        } else {
            return (hours / 24) + " days ago";
        }
    }
    
    public boolean isRecentlyUpdated() {
        if (updatedAt == null) return false;
        return updatedAt.isAfter(LocalDateTime.now().minusHours(24));
    }
    
    public boolean isEffectiveNow() {
        if (effectiveDate == null) return isActive();
        return effectiveDate.isBefore(LocalDateTime.now()) && isActive();
    }
}
