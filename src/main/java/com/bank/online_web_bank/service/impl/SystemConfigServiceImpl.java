package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.entity.SystemConfig;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.ConfigCategory;
import com.bank.online_web_bank.enums.ConfigStatus;
import com.bank.online_web_bank.enums.ConfigType;
import com.bank.online_web_bank.repository.SystemConfigRepository;
import com.bank.online_web_bank.service.SystemConfigService;
import com.bank.online_web_bank.service.AuditLogService;
import com.bank.online_web_bank.exception.custom.SystemConfigException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * SystemConfigServiceImpl - University Level Implementation
 * Simple system configuration management with basic caching
 */
@Slf4j
@Service
@Transactional
public class SystemConfigServiceImpl implements SystemConfigService {
    
    @Autowired
    private SystemConfigRepository systemConfigRepository;
    
    @Autowired
    private AuditLogService auditLogService;
    
    // In-memory cache for university demo
    private final Map<String, String> configCache = new ConcurrentHashMap<>();
    private final Map<String, List<String>> configHistory = new ConcurrentHashMap<>();
    
    // Default configurations
    private final Map<String, String> defaultConfigs = Map.of(
        "HOME_LOAN_INTEREST_RATE", "8.5",
        "PERSONAL_LOAN_INTEREST_RATE", "12.5",
        "CAR_LOAN_INTEREST_RATE", "9.0",
        "DAILY_WITHDRAWAL_LIMIT", "50000.00",
        "TRANSFER_LIMIT", "100000.00",
        "MIN_BALANCE_SAVINGS", "1000.00",
        "TRANSACTION_FEE", "25.00",
        "SESSION_TIMEOUT_MINUTES", "30",
        "MAX_FAILED_LOGIN_ATTEMPTS", "5"
    );
    
    // ========== CONFIGURATION MANAGEMENT ==========
    
    @Override
    public SystemConfig createConfig(String configKey, String configValue, String description, 
                                   ConfigCategory category, User createdBy) {
        try {
            if (systemConfigRepository.existsByConfigKey(configKey)) {
                throw new SystemConfigException("Configuration already exists: " + configKey);
            }
            
            SystemConfig config = SystemConfig.builder()
                    .configKey(configKey)
                    .configValue(configValue)
                    .description(description)
                    .category(category)
                    .configType(determineConfigType(configKey))
                    .status(ConfigStatus.ACTIVE)
                    .displayName(generateDisplayName(configKey))
                    .updatedBy(createdBy.getUserId())
                    .effectiveDate(LocalDateTime.now())
                    .build();
            
            SystemConfig savedConfig = systemConfigRepository.save(config);
            
            // Update cache
            configCache.put(configKey, configValue);
            
            // Log audit
            auditLogService.createAuditLog(createdBy, "CONFIG_CREATED", 
                "Created configuration: " + configKey + " = " + configValue, null);
            
            log.info("Configuration created: {} = {} by {}", configKey, configValue, createdBy.getEmail());
            return savedConfig;
            
        } catch (Exception e) {
            log.error("Error creating configuration: {}", e.getMessage());
            throw new SystemConfigException("Failed to create configuration", e);
        }
    }
    
    @Override
    public SystemConfig updateConfig(String configKey, String newValue, User updatedBy) {
        try {
            SystemConfig config = systemConfigRepository.findByConfigKey(configKey)
                    .orElseThrow(() -> new SystemConfigException("Configuration not found: " + configKey));
            
            String oldValue = config.getConfigValue();
            config.setOldValue(oldValue);
            config.setConfigValue(newValue);
            config.setUpdatedBy(updatedBy.getUserId());
            config.setEffectiveDate(LocalDateTime.now());
            
            SystemConfig updatedConfig = systemConfigRepository.save(config);
            
            // Update cache
            configCache.put(configKey, newValue);
            
            // Store history
            configHistory.computeIfAbsent(configKey, k -> new ArrayList<>())
                        .add(oldValue + " -> " + newValue + " by " + updatedBy.getEmail());
            
            // Log audit
            auditLogService.createAuditLog(updatedBy, "CONFIG_UPDATED", 
                "Updated configuration: " + configKey + " from " + oldValue + " to " + newValue, null);
            
            log.info("Configuration updated: {} = {} by {}", configKey, newValue, updatedBy.getEmail());
            return updatedConfig;
            
        } catch (Exception e) {
            log.error("Error updating configuration: {}", e.getMessage());
            throw new SystemConfigException("Failed to update configuration", e);
        }
    }
    
    @Override
    public SystemConfig updateConfigWithValidation(String configKey, String newValue, User updatedBy) {
        if (!validateConfigValue(configKey, newValue)) {
            throw new SystemConfigException("Invalid configuration value for: " + configKey);
        }
        return updateConfig(configKey, newValue, updatedBy);
    }
    
    @Override
    public void deleteConfig(String configKey, User deletedBy) {
        try {
            SystemConfig config = systemConfigRepository.findByConfigKey(configKey)
                    .orElseThrow(() -> new SystemConfigException("Configuration not found: " + configKey));
            
            config.setStatus(ConfigStatus.ARCHIVED);
            systemConfigRepository.save(config);
            
            // Remove from cache
            configCache.remove(configKey);
            
            auditLogService.createAuditLog(deletedBy, "CONFIG_DELETED", 
                "Deleted configuration: " + configKey, null);
            
            log.info("Configuration deleted: {} by {}", configKey, deletedBy.getEmail());
            
        } catch (Exception e) {
            throw new SystemConfigException("Failed to delete configuration", e);
        }
    }
    
    @Override
    public SystemConfig toggleConfigStatus(String configKey, User updatedBy) {
        SystemConfig config = systemConfigRepository.findByConfigKey(configKey)
                .orElseThrow(() -> new SystemConfigException("Configuration not found: " + configKey));
        
        ConfigStatus newStatus = config.isActive() ? ConfigStatus.ARCHIVED : ConfigStatus.ACTIVE;
        config.setStatus(newStatus);
        config.setUpdatedBy(updatedBy.getUserId());
        
        return systemConfigRepository.save(config);
    }
    
    // ========== CONFIGURATION RETRIEVAL ==========
    
    @Override
    public Optional<SystemConfig> getConfig(String configKey) {
        return systemConfigRepository.findByConfigKeyAndStatus(configKey, ConfigStatus.ACTIVE);
    }
    
    @Override
    public String getConfigValue(String configKey) {
        // Check cache first
        String cachedValue = configCache.get(configKey);
        if (cachedValue != null) {
            return cachedValue;
        }
        
        // Check database
        Optional<SystemConfig> config = getConfig(configKey);
        if (config.isPresent()) {
            String value = config.get().getConfigValue();
            configCache.put(configKey, value);
            return value;
        }
        
        // Return default if available
        return defaultConfigs.get(configKey);
    }
    
    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        String value = getConfigValue(configKey);
        return value != null ? value : defaultValue;
    }
    
    @Override
    public Integer getIntConfigValue(String configKey) {
        String value = getConfigValue(configKey);
        try {
            return value != null ? Integer.valueOf(value) : null;
        } catch (NumberFormatException e) {
            log.warn("Invalid integer configuration value for {}: {}", configKey, value);
            return null;
        }
    }
    
    @Override
    public BigDecimal getDecimalConfigValue(String configKey) {
        String value = getConfigValue(configKey);
        try {
            return value != null ? new BigDecimal(value) : null;
        } catch (NumberFormatException e) {
            log.warn("Invalid decimal configuration value for {}: {}", configKey, value);
            return null;
        }
    }
    
    @Override
    public Boolean getBooleanConfigValue(String configKey) {
        String value = getConfigValue(configKey);
        return value != null ? Boolean.valueOf(value) : null;
    }
    
    @Override
    public List<SystemConfig> getAllConfigurations() {
        return systemConfigRepository.findAll();
    }
    
    @Override
    public List<SystemConfig> getConfigurationsByCategory(ConfigCategory category) {
        return systemConfigRepository.findByCategory(category);
    }
    
    @Override
    public List<SystemConfig> getActiveConfigurations() {
        return systemConfigRepository.findAllActiveConfigs();
    }
    
    // ========== INTEREST RATE MANAGEMENT ==========
    
    @Override
    public BigDecimal getInterestRate(String loanType) {
        String configKey = loanType.toUpperCase() + "_INTEREST_RATE";
        return getDecimalConfigValue(configKey);
    }
    
    @Override
    public SystemConfig updateInterestRate(String loanType, BigDecimal newRate, User updatedBy) {
        if (!validateInterestRate(newRate)) {
            throw new SystemConfigException("Invalid interest rate: " + newRate);
        }
        
        String configKey = loanType.toUpperCase() + "_INTEREST_RATE";
        return updateConfig(configKey, newRate.toString(), updatedBy);
    }
    
    @Override
    public Map<String, BigDecimal> getAllInterestRates() {
        List<SystemConfig> rates = systemConfigRepository.findAllInterestRates();
        return rates.stream()
                .collect(Collectors.toMap(
                    SystemConfig::getConfigKey,
                    config -> new BigDecimal(config.getConfigValue())
                ));
    }
    
    @Override
    public List<SystemConfig> bulkUpdateInterestRates(Map<String, BigDecimal> rates, User updatedBy) {
        List<SystemConfig> updatedConfigs = new ArrayList<>();
        
        for (Map.Entry<String, BigDecimal> entry : rates.entrySet()) {
            try {
                SystemConfig updated = updateInterestRate(entry.getKey(), entry.getValue(), updatedBy);
                updatedConfigs.add(updated);
            } catch (Exception e) {
                log.warn("Failed to update interest rate for {}: {}", entry.getKey(), e.getMessage());
            }
        }
        
        return updatedConfigs;
    }
    
    // ========== BANKING LIMITS MANAGEMENT ==========
    
    @Override
    public BigDecimal getTransactionLimit(String limitType) {
        String configKey = limitType.toUpperCase() + "_LIMIT";
        return getDecimalConfigValue(configKey);
    }
    
    @Override
    public SystemConfig updateTransactionLimit(String limitType, BigDecimal newLimit, User updatedBy) {
        if (!validateTransactionLimit(newLimit)) {
            throw new SystemConfigException("Invalid transaction limit: " + newLimit);
        }
        
        String configKey = limitType.toUpperCase() + "_LIMIT";
        return updateConfig(configKey, newLimit.toString(), updatedBy);
    }
    
    @Override
    public BigDecimal getDailyWithdrawalLimit() {
        return getDecimalConfigValue("DAILY_WITHDRAWAL_LIMIT");
    }
    
    @Override
    public BigDecimal getTransferLimit() {
        return getDecimalConfigValue("TRANSFER_LIMIT");
    }
    
    @Override
    public BigDecimal getMinimumBalance(String accountType) {
        String configKey = "MIN_BALANCE_" + accountType.toUpperCase();
        return getDecimalConfigValue(configKey);
    }
    
    // ========== FEE MANAGEMENT ==========
    
    @Override
    public BigDecimal getTransactionFee(String transactionType) {
        String configKey = transactionType.toUpperCase() + "_FEE";
        return getDecimalConfigValue(configKey);
    }
    
    @Override
    public SystemConfig updateTransactionFee(String transactionType, BigDecimal newFee, User updatedBy) {
        String configKey = transactionType.toUpperCase() + "_FEE";
        return updateConfig(configKey, newFee.toString(), updatedBy);
    }
    
    @Override
    public BigDecimal getProcessingFee(String serviceType) {
        String configKey = serviceType.toUpperCase() + "_PROCESSING_FEE";
        return getDecimalConfigValue(configKey);
    }
    
    @Override
    public Map<String, BigDecimal> getAllFees() {
        Map<String, BigDecimal> fees = new HashMap<>();
        List<SystemConfig> feeConfigs = systemConfigRepository.findActiveConfigsByType(ConfigType.FEE_STRUCTURE);
        
        for (SystemConfig config : feeConfigs) {
            try {
                fees.put(config.getConfigKey(), new BigDecimal(config.getConfigValue()));
            } catch (NumberFormatException e) {
                log.warn("Invalid fee value for {}: {}", config.getConfigKey(), config.getConfigValue());
            }
        }
        
        return fees;
    }
    
    // ========== OPERATIONAL PARAMETERS ==========
    
    @Override
    public Integer getMaxFailedLoginAttempts() {
        return getIntConfigValue("MAX_FAILED_LOGIN_ATTEMPTS");
    }
    
    @Override
    public Integer getSessionTimeoutMinutes() {
        return getIntConfigValue("SESSION_TIMEOUT_MINUTES");
    }
    
    @Override
    public Integer getOTPValidityMinutes() {
        return getIntConfigValue("OTP_VALIDITY_MINUTES");
    }
    
    @Override
    public Integer getMaxConcurrentSessions() {
        return getIntConfigValue("MAX_CONCURRENT_SESSIONS");
    }
    
    @Override
    public Integer getAccountLockoutHours() {
        return getIntConfigValue("ACCOUNT_LOCKOUT_HOURS");
    }
    
    // ========== SYSTEM MAINTENANCE ==========
    
    @Override
    public Boolean isMaintenanceMode() {
        return getBooleanConfigValue("MAINTENANCE_MODE");
    }
    
    @Override
    public SystemConfig enableMaintenanceMode(String reason, User enabledBy) {
        try {
            SystemConfig config = updateConfig("MAINTENANCE_MODE", "true", enabledBy);
            updateConfig("MAINTENANCE_REASON", reason, enabledBy);
            updateConfig("MAINTENANCE_START_TIME", LocalDateTime.now().toString(), enabledBy);
            
            log.warn("Maintenance mode enabled by: {} - Reason: {}", enabledBy.getEmail(), reason);
            return config;
            
        } catch (Exception e) {
            throw new SystemConfigException("Failed to enable maintenance mode", e);
        }
    }
    
    @Override
    public SystemConfig disableMaintenanceMode(User disabledBy) {
        try {
            SystemConfig config = updateConfig("MAINTENANCE_MODE", "false", disabledBy);
            updateConfig("MAINTENANCE_END_TIME", LocalDateTime.now().toString(), disabledBy);
            
            log.info("Maintenance mode disabled by: {}", disabledBy.getEmail());
            return config;
            
        } catch (Exception e) {
            throw new SystemConfigException("Failed to disable maintenance mode", e);
        }
    }
    
    @Override
    public Map<String, String> getSystemStatus() {
        Map<String, String> status = new HashMap<>();
        status.put("maintenanceMode", String.valueOf(isMaintenanceMode()));
        status.put("systemVersion", getConfigValue("SYSTEM_VERSION", "1.0.0"));
        status.put("lastUpdate", getConfigValue("LAST_SYSTEM_UPDATE", "Unknown"));
        return status;
    }
    
    // ========== CONFIGURATION VALIDATION ==========
    
    @Override
    public boolean validateConfigValue(String configKey, String configValue) {
        if (configKey == null || configValue == null) {
            return false;
        }
        
        // Interest rate validation
        if (configKey.contains("INTEREST_RATE")) {
            try {
                BigDecimal rate = new BigDecimal(configValue);
                return rate.compareTo(BigDecimal.ZERO) > 0 && rate.compareTo(new BigDecimal("50")) <= 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        
        // Limit validation
        if (configKey.contains("LIMIT")) {
            try {
                BigDecimal limit = new BigDecimal(configValue);
                return limit.compareTo(BigDecimal.ZERO) >= 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        
        // Boolean validation
        if (configKey.contains("MODE") || configKey.contains("ENABLED")) {
            return "true".equalsIgnoreCase(configValue) || "false".equalsIgnoreCase(configValue);
        }
        
        return true; // Default validation passes
    }
    
    @Override
    public boolean validateInterestRate(BigDecimal rate) {
        return rate != null && rate.compareTo(BigDecimal.ZERO) > 0 && rate.compareTo(new BigDecimal("50")) <= 0;
    }
    
    @Override
    public boolean validateTransactionLimit(BigDecimal limit) {
        return limit != null && limit.compareTo(BigDecimal.ZERO) >= 0 && 
               limit.compareTo(new BigDecimal("10000000")) <= 0; // 10 million max
    }
    
    @Override
    public Map<String, String> getValidationRules(String configKey) {
        Map<String, String> rules = new HashMap<>();
        
        if (configKey.contains("INTEREST_RATE")) {
            rules.put("type", "decimal");
            rules.put("min", "0.01");
            rules.put("max", "50.00");
            rules.put("description", "Interest rate must be between 0.01% and 50%");
        } else if (configKey.contains("LIMIT")) {
            rules.put("type", "decimal");
            rules.put("min", "0");
            rules.put("max", "10000000");
            rules.put("description", "Limit must be between 0 and 10,000,000");
        } else if (configKey.contains("TIMEOUT") || configKey.contains("ATTEMPTS")) {
            rules.put("type", "integer");
            rules.put("min", "1");
            rules.put("max", "999");
            rules.put("description", "Must be a positive integer");
        }
        
        return rules;
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private ConfigType determineConfigType(String configKey) {
        if (configKey.contains("INTEREST_RATE")) return ConfigType.INTEREST_RATE;
        if (configKey.contains("LIMIT")) return ConfigType.TRANSACTION_LIMIT;
        if (configKey.contains("FEE")) return ConfigType.FEE_STRUCTURE;
        if (configKey.contains("SECURITY") || configKey.contains("PASSWORD")) return ConfigType.SECURITY_SETTING;
        if (configKey.contains("NOTIFICATION")) return ConfigType.NOTIFICATION_SETTING;
        return ConfigType.SYSTEM_PARAMETER;
    }
    
    private String generateDisplayName(String configKey) {
        String[] words = configKey.replace("_", " ").toLowerCase().split("\\s+");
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
    
    // ========== SIMPLIFIED STUBS FOR REMAINING METHODS ==========
    
    @Override public Map<String, Boolean> getEmailNotificationSettings() { 
        Map<String, Boolean> settings = new HashMap<>();
        settings.put("TRANSACTION_ALERTS", true);
        settings.put("SECURITY_ALERTS", true);
        return settings;
    }
    
    @Override public Map<String, Boolean> getSMSNotificationSettings() { 
        Map<String, Boolean> settings = new HashMap<>();
        settings.put("OTP_SMS", true);
        settings.put("TRANSACTION_SMS", true);
        return settings;
    }
    
    @Override public SystemConfig updateNotificationSetting(String settingKey, Boolean enabled, User updatedBy) {
        return updateConfig(settingKey, enabled.toString(), updatedBy);
    }
    
    @Override public Map<String, Object> getPasswordPolicySettings() {
        Map<String, Object> policy = new HashMap<>();
        policy.put("minLength", 8);
        policy.put("requireUppercase", true);
        policy.put("requireSpecialChar", true);
        return policy;
    }
    
    @Override public List<SystemConfig> updatePasswordPolicy(Map<String, Object> policySettings, User updatedBy) {
        List<SystemConfig> updated = new ArrayList<>();
        for (Map.Entry<String, Object> entry : policySettings.entrySet()) {
            updated.add(updateConfig("PASSWORD_" + entry.getKey().toUpperCase(), 
                                   entry.getValue().toString(), updatedBy));
        }
        return updated;
    }
    
    @Override public Map<String, String> getEncryptionSettings() { return new HashMap<>(); }
    @Override public Integer getAuditLogRetentionDays() { return getIntConfigValue("AUDIT_LOG_RETENTION_DAYS"); }
    @Override public String getBusinessRule(String ruleKey) { return getConfigValue(ruleKey); }
    @Override public SystemConfig updateBusinessRule(String ruleKey, String ruleValue, User updatedBy) { 
        return updateConfig(ruleKey, ruleValue, updatedBy); 
    }
    @Override public Map<String, String> getAllBusinessRules() { return new HashMap<>(); }
    @Override public boolean validateBusinessRule(String ruleKey, String ruleValue) { return true; }
    
    @Override public List<Map<String, Object>> getConfigurationHistory(String configKey) {
        List<String> history = configHistory.getOrDefault(configKey, new ArrayList<>());
        return history.stream()
                .map(entry -> {
                    Map<String, Object> historyEntry = new HashMap<>();
                    historyEntry.put("change", entry);
                    historyEntry.put("timestamp", LocalDateTime.now());
                    return historyEntry;
                })
                .collect(Collectors.toList());
    }
    
    @Override public List<Map<String, Object>> getRecentConfigurationChanges(int limit) { return new ArrayList<>(); }
    @Override public SystemConfig rollbackConfiguration(String configKey, User rolledBackBy) { 
        throw new SystemConfigException("Rollback not implemented in demo version");
    }
    
    @Override public List<SystemConfig> searchConfigurations(String keyword) {
        return getAllConfigurations().stream()
                .filter(config -> config.getConfigKey().toLowerCase().contains(keyword.toLowerCase()) ||
                                config.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    @Override public List<SystemConfig> filterConfigurations(ConfigCategory category, ConfigStatus status, String searchTerm) {
        return getAllConfigurations().stream()
                .filter(config -> (category == null || config.getCategory() == category) &&
                                (status == null || config.getStatus() == status) &&
                                (searchTerm == null || config.getConfigKey().contains(searchTerm)))
                .collect(Collectors.toList());
    }
    
    @Override public List<SystemConfig> getConfigurationsModifiedBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return getAllConfigurations().stream()
                .filter(config -> config.getUpdatedAt().isAfter(startDate) && 
                                config.getUpdatedAt().isBefore(endDate))
                .collect(Collectors.toList());
    }
    
    @Override public Map<String, Object> getConfigurationStatistics() { 
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalConfigs", getAllConfigurations().size());
        stats.put("activeConfigs", getActiveConfigurations().size());
        return stats;
    }
    @Override public List<Map<String, Object>> getMostChangedConfigurations(int limit) { return new ArrayList<>(); }
    @Override public Map<String, Object> getChangeFrequencyReport() { return new HashMap<>(); }
    
    @Override public String exportConfigurations(List<String> configKeys) { return "{}"; }
    @Override public List<SystemConfig> importConfigurations(String jsonConfig, User importedBy) { return new ArrayList<>(); }
    @Override public String backupAllConfigurations() { return "{}"; }
    @Override public List<SystemConfig> restoreConfigurationsFromBackup(String backupData, User restoredBy) { return new ArrayList<>(); }
    
    @Override public List<String> checkConfigurationConsistency() { return new ArrayList<>(); }
    @Override public Map<String, Boolean> validateAllConfigurations() { return new HashMap<>(); }
    @Override public Map<String, Object> getConfigurationHealthStatus() { return Map.of("status", "HEALTHY"); }
    
    @Override public boolean configurationExists(String configKey) { 
        return systemConfigRepository.existsByConfigKey(configKey);
    }
    @Override public boolean canModifyConfiguration(String configKey, User user) { return user.canManageStaff(); }
    @Override public String getDefaultValue(String configKey) { return defaultConfigs.get(configKey); }
    @Override public void refreshConfigurationCache() { configCache.clear(); }
    @Override public List<ConfigCategory> getAvailableCategories() { return Arrays.asList(ConfigCategory.values()); }
}
