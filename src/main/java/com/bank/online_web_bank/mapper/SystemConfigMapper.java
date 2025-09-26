package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.CreateSystemConfigRequest;
import com.bank.online_web_bank.dto.request.UpdateSystemConfigRequest;
import com.bank.online_web_bank.dto.response.SystemConfigResponse;
import com.bank.online_web_bank.entity.SystemConfig;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.ConfigStatus;
import com.bank.online_web_bank.enums.ConfigType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SystemConfigMapper - Simple mapper for system configuration operations
 * University Level Implementation for Sri Lankan banking system
 */
public class SystemConfigMapper {
    
    // CreateSystemConfigRequest → SystemConfig entity
    public static SystemConfig toEntity(CreateSystemConfigRequest request, User createdBy) {
        if (request == null || createdBy == null) {
            return null;
        }
        
        return SystemConfig.builder()
                .configKey(request.getFormattedKey())
                .configValue(request.getConfigValue())
                .configType(request.getConfigType() != null ? request.getConfigType() : 
                           determineConfigType(request.getConfigKey()))
                .category(request.getCategory())
                .status(ConfigStatus.ACTIVE)
                .description(request.getDescription())
                .displayName(request.getGeneratedDisplayName())
                .updatedBy(createdBy.getUserId())
                .effectiveDate(LocalDateTime.now())
                .build();
    }
    
    // SystemConfig entity → SystemConfigResponse
    public static SystemConfigResponse toResponse(SystemConfig config) {
        if (config == null) {
            return null;
        }
        
        return SystemConfigResponse.builder()
                .configId(config.getConfigId())
                .configKey(config.getConfigKey())
                .configValue(config.getConfigValue())
                .oldValue(config.getOldValue())
                .configType(config.getConfigType())
                .category(config.getCategory())
                .status(config.getStatus())
                .displayName(config.getDisplayName())
                .description(config.getDescription())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .effectiveDate(config.getEffectiveDate())
                .updatedById(config.getUpdatedBy())
                .isValid(validateConfigValue(config.getConfigKey(), config.getConfigValue()))
                .validationMessage(getValidationMessage(config))
                .validationRules(getValidationRules(config.getConfigKey()))
                .build();
    }
    
    // Update SystemConfig with UpdateSystemConfigRequest
    public static void updateEntity(SystemConfig config, UpdateSystemConfigRequest request, User updatedBy) {
        if (config == null || request == null || updatedBy == null) {
            return;
        }
        
        // Store old value before updating
        if (request.hasValueUpdate() && !request.getConfigValue().equals(config.getConfigValue())) {
            config.setOldValue(config.getConfigValue());
            config.setConfigValue(request.getConfigValue());
        }
        
        if (request.hasDescriptionUpdate()) {
            config.setDescription(request.getDescription());
        }
        
        if (request.hasDisplayNameUpdate()) {
            config.setDisplayName(request.getDisplayName());
        }
        
        if (request.hasStatusUpdate()) {
            config.setStatus(request.getStatus());
        }
        
        // Update metadata
        config.setUpdatedBy(updatedBy.getUserId());
        config.setEffectiveDate(LocalDateTime.now());
    }
    
    // Convert list of configs to response list
    public static List<SystemConfigResponse> toResponseList(List<SystemConfig> configs) {
        if (configs == null) {
            return null;
        }
        
        return configs.stream()
                .map(SystemConfigMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // Create summary response for listing views
    public static SystemConfigResponse toSummaryResponse(SystemConfig config) {
        if (config == null) {
            return null;
        }
        
        return SystemConfigResponse.builder()
                .configId(config.getConfigId())
                .configKey(config.getConfigKey())
                .configValue(config.getConfigValue())
                .configType(config.getConfigType())
                .category(config.getCategory())
                .status(config.getStatus())
                .displayName(config.getDisplayName())
                .updatedAt(config.getUpdatedAt())
                .effectiveDate(config.getEffectiveDate())
                .isValid(validateConfigValue(config.getConfigKey(), config.getConfigValue()))
                .build();
    }
    
    // Helper method to determine config type from key
    private static ConfigType determineConfigType(String configKey) {
        if (configKey == null) return ConfigType.SYSTEM_PARAMETER;
        
        String key = configKey.toUpperCase();
        if (key.contains("INTEREST_RATE")) return ConfigType.INTEREST_RATE;
        if (key.contains("LIMIT")) return ConfigType.TRANSACTION_LIMIT;
        if (key.contains("FEE")) return ConfigType.FEE_STRUCTURE;
        if (key.contains("SECURITY") || key.contains("PASSWORD")) return ConfigType.SECURITY_SETTING;
        if (key.contains("NOTIFICATION")) return ConfigType.NOTIFICATION_SETTING;
        if (key.contains("CURRENCY")) return ConfigType.CURRENCY_SETTING;
        if (key.contains("TIME") || key.contains("TIMEOUT")) return ConfigType.TIME_SETTING;
        if (key.contains("RULE")) return ConfigType.BUSINESS_RULE;
        if (key.contains("VALIDATION")) return ConfigType.VALIDATION_RULE;
        
        return ConfigType.SYSTEM_PARAMETER;
    }
    
    // Helper method to validate config value
    private static Boolean validateConfigValue(String configKey, String configValue) {
        if (configKey == null || configValue == null) {
            return false;
        }
        
        try {
            // Interest rate validation
            if (configKey.contains("INTEREST_RATE")) {
                double rate = Double.parseDouble(configValue);
                return rate > 0 && rate <= 50;
            }
            
            // Limit validation
            if (configKey.contains("LIMIT")) {
                double limit = Double.parseDouble(configValue);
                return limit >= 0;
            }
            
            // Fee validation
            if (configKey.contains("FEE")) {
                double fee = Double.parseDouble(configValue);
                return fee >= 0;
            }
            
            // Boolean validation
            if (configKey.contains("MODE") || configKey.contains("ENABLED")) {
                return "true".equalsIgnoreCase(configValue) || "false".equalsIgnoreCase(configValue);
            }
            
            // Integer validation for timeouts and attempts
            if (configKey.contains("TIMEOUT") || configKey.contains("ATTEMPTS")) {
                int value = Integer.parseInt(configValue);
                return value > 0;
            }
            
            return true; // Default to valid
            
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    // Helper method to get validation message
    private static String getValidationMessage(SystemConfig config) {
        if (config == null) return null;
        
        String key = config.getConfigKey();
        String value = config.getConfigValue();
        
        if (!validateConfigValue(key, value)) {
            if (key.contains("INTEREST_RATE")) {
                return "Interest rate must be a number between 0.01 and 50";
            }
            if (key.contains("LIMIT") || key.contains("FEE")) {
                return "Value must be a non-negative number";
            }
            if (key.contains("MODE") || key.contains("ENABLED")) {
                return "Value must be 'true' or 'false'";
            }
            if (key.contains("TIMEOUT") || key.contains("ATTEMPTS")) {
                return "Value must be a positive integer";
            }
            return "Invalid configuration value";
        }
        
        return null; // Valid configuration
    }
    
    // Helper method to get validation rules
    private static String getValidationRules(String configKey) {
        if (configKey == null) return null;
        
        if (configKey.contains("INTEREST_RATE")) {
            return "Decimal: 0.01 - 50.00";
        }
        if (configKey.contains("LIMIT")) {
            return "Decimal: >= 0";
        }
        if (configKey.contains("FEE")) {
            return "Decimal: >= 0";
        }
        if (configKey.contains("MODE") || configKey.contains("ENABLED")) {
            return "Boolean: true/false";
        }
        if (configKey.contains("TIMEOUT") || configKey.contains("ATTEMPTS")) {
            return "Integer: > 0";
        }
        
        return "Text: Any value";
    }
    
    // Validation helper for create request
    public static boolean isValidCreateRequest(CreateSystemConfigRequest request) {
        if (request == null) {
            return false;
        }
        
        return request.hasValidKey() && 
               request.hasValidValue() && 
               request.getCategory() != null;
    }
    
    // Validation helper for update request
    public static boolean isValidUpdateRequest(UpdateSystemConfigRequest request) {
        if (request == null) {
            return false;
        }
        
        return request.hasAnyUpdate();
    }
    
    // Helper method to check if config requires approval
    public static boolean requiresApproval(String configKey) {
        if (configKey == null) return false;
        
        return configKey.contains("INTEREST_RATE") || 
               configKey.contains("SECURITY") || 
               configKey.contains("MAINTENANCE");
    }
    
    // Helper method to check if config is critical
    public static boolean isCriticalConfig(String configKey) {
        if (configKey == null) return false;
        
        return configKey.contains("SECURITY") || 
               configKey.contains("PASSWORD") || 
               configKey.contains("ENCRYPTION") ||
               configKey.contains("MAINTENANCE");
    }
    
    // Helper method to format display value
    public static String formatDisplayValue(SystemConfig config) {
        if (config == null || config.getConfigValue() == null) {
            return "Not set";
        }
        
        String key = config.getConfigKey();
        String value = config.getConfigValue();
        
        try {
            if (key.contains("INTEREST_RATE")) {
                return Double.parseDouble(value) + "%";
            }
            
            if (key.contains("LIMIT") || key.contains("FEE")) {
                return "LKR " + String.format("%,.2f", Double.parseDouble(value));
            }
            
            if (key.contains("MODE") || key.contains("ENABLED")) {
                return Boolean.parseBoolean(value) ? "Enabled" : "Disabled";
            }
            
            if (key.contains("TIMEOUT")) {
                return value + " minutes";
            }
            
            if (key.contains("ATTEMPTS")) {
                return value + " attempts";
            }
            
        } catch (NumberFormatException e) {
            // Return raw value if formatting fails
        }
        
        return value;
    }
    
    // Helper method to create configuration map for export
    public static java.util.Map<String, Object> toExportMap(SystemConfig config) {
        if (config == null) {
            return null;
        }
        
        java.util.Map<String, Object> exportMap = new java.util.HashMap<>();
        exportMap.put("configKey", config.getConfigKey());
        exportMap.put("configValue", config.getConfigValue());
        exportMap.put("configType", config.getConfigType().name());
        exportMap.put("category", config.getCategory().name());
        exportMap.put("description", config.getDescription());
        exportMap.put("displayName", config.getDisplayName());
        exportMap.put("effectiveDate", config.getEffectiveDate());
        
        return exportMap;
    }
    
    // Helper method to create configuration from import map
    public static SystemConfig fromImportMap(java.util.Map<String, Object> importMap, User importedBy) {
        if (importMap == null || importedBy == null) {
            return null;
        }
        
        return SystemConfig.builder()
                .configKey((String) importMap.get("configKey"))
                .configValue((String) importMap.get("configValue"))
                .configType(ConfigType.valueOf((String) importMap.get("configType")))
                .category(com.bank.online_web_bank.enums.ConfigCategory.valueOf((String) importMap.get("category")))
                .description((String) importMap.get("description"))
                .displayName((String) importMap.get("displayName"))
                .status(ConfigStatus.ACTIVE)
                .updatedBy(importedBy.getUserId())
                .effectiveDate(LocalDateTime.now())
                .build();
    }
}
