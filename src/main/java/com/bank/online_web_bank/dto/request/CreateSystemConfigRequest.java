package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.bank.online_web_bank.enums.ConfigCategory;
import com.bank.online_web_bank.enums.ConfigType;

import jakarta.validation.constraints.*;

/**
 * CreateSystemConfigRequest - DTO for creating system configurations
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSystemConfigRequest {
    
    @NotBlank(message = "Configuration key is required")
    @Size(max = 100, message = "Configuration key cannot exceed 100 characters")
    @Pattern(regexp = "^[A-Z_]+$", message = "Configuration key must contain only uppercase letters and underscores")
    private String configKey;
    
    @NotBlank(message = "Configuration value is required")
    @Size(max = 500, message = "Configuration value cannot exceed 500 characters")
    private String configValue;
    
    @NotNull(message = "Configuration category is required")
    private ConfigCategory category;
    
    private ConfigType configType;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    @Size(max = 200, message = "Display name cannot exceed 200 characters")
    private String displayName;
    
    // Validation helper methods
    public boolean hasValidKey() {
        return configKey != null && configKey.matches("^[A-Z_]+$");
    }
    
    public boolean hasValidValue() {
        return configValue != null && !configValue.trim().isEmpty();
    }
    
    public boolean isInterestRateConfig() {
        return configKey != null && configKey.contains("INTEREST_RATE");
    }
    
    public boolean isLimitConfig() {
        return configKey != null && configKey.contains("LIMIT");
    }
    
    public boolean isFeeConfig() {
        return configKey != null && configKey.contains("FEE");
    }
    
    public boolean isBooleanConfig() {
        return configValue != null && 
               ("true".equalsIgnoreCase(configValue) || "false".equalsIgnoreCase(configValue));
    }
    
    public boolean isNumericConfig() {
        if (configValue == null) return false;
        try {
            Double.parseDouble(configValue);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public String getFormattedKey() {
        return configKey != null ? configKey.toUpperCase().replace(" ", "_") : null;
    }
    
    public String getGeneratedDisplayName() {
        if (displayName != null && !displayName.trim().isEmpty()) {
            return displayName;
        }
        
        if (configKey != null) {
            String[] words = configKey.replace("_", " ").toLowerCase().split(" ");
            StringBuilder result = new StringBuilder();
            for (String word : words) {
                if (!word.isEmpty()) {
                    result.append(Character.toUpperCase(word.charAt(0)))
                          .append(word.substring(1))
                          .append(" ");
                }
            }
            return result.toString().trim();
        }
        
        return null;
    }
}
