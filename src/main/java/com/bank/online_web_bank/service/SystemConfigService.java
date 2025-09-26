package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.SystemConfig;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.ConfigCategory;
import com.bank.online_web_bank.enums.ConfigStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * SystemConfigService - University Level Interface
 * Comprehensive system configuration management for banking operations
 * Handles interest rates, limits, fees, and operational parameters
 */
public interface SystemConfigService {
    
    // ========== CONFIGURATION MANAGEMENT ==========
    
    /**
     * Create new system configuration
     */
    SystemConfig createConfig(String configKey, String configValue, String description, 
                             ConfigCategory category, User createdBy);
    
    /**
     * Update existing configuration
     */
    SystemConfig updateConfig(String configKey, String newValue, User updatedBy);
    
    /**
     * Update configuration with validation
     */
    SystemConfig updateConfigWithValidation(String configKey, String newValue, User updatedBy);
    
    /**
     * Delete configuration
     */
    void deleteConfig(String configKey, User deletedBy);
    
    /**
     * Enable/Disable configuration
     */
    SystemConfig toggleConfigStatus(String configKey, User updatedBy);
    
    // ========== CONFIGURATION RETRIEVAL ==========
    
    /**
     * Get configuration by key
     */
    Optional<SystemConfig> getConfig(String configKey);
    
    /**
     * Get configuration value as string
     */
    String getConfigValue(String configKey);
    
    /**
     * Get configuration value with default
     */
    String getConfigValue(String configKey, String defaultValue);
    
    /**
     * Get configuration value as integer
     */
    Integer getIntConfigValue(String configKey);
    
    /**
     * Get configuration value as decimal
     */
    BigDecimal getDecimalConfigValue(String configKey);
    
    /**
     * Get configuration value as boolean
     */
    Boolean getBooleanConfigValue(String configKey);
    
    /**
     * Get all configurations
     */
    List<SystemConfig> getAllConfigurations();
    
    /**
     * Get configurations by category
     */
    List<SystemConfig> getConfigurationsByCategory(ConfigCategory category);
    
    /**
     * Get active configurations only
     */
    List<SystemConfig> getActiveConfigurations();
    
    // ========== INTEREST RATE MANAGEMENT ==========
    
    /**
     * Get current interest rate for loan type
     */
    BigDecimal getInterestRate(String loanType);
    
    /**
     * Update interest rate
     */
    SystemConfig updateInterestRate(String loanType, BigDecimal newRate, User updatedBy);
    
    /**
     * Get all interest rates
     */
    Map<String, BigDecimal> getAllInterestRates();
    
    /**
     * Update multiple interest rates
     */
    List<SystemConfig> bulkUpdateInterestRates(Map<String, BigDecimal> rates, User updatedBy);
    
    // ========== BANKING LIMITS MANAGEMENT ==========
    
    /**
     * Get transaction limit
     */
    BigDecimal getTransactionLimit(String limitType);
    
    /**
     * Update transaction limit
     */
    SystemConfig updateTransactionLimit(String limitType, BigDecimal newLimit, User updatedBy);
    
    /**
     * Get daily withdrawal limit
     */
    BigDecimal getDailyWithdrawalLimit();
    
    /**
     * Get transfer limit
     */
    BigDecimal getTransferLimit();
    
    /**
     * Get minimum balance requirement
     */
    BigDecimal getMinimumBalance(String accountType);
    
    // ========== FEE MANAGEMENT ==========
    
    /**
     * Get transaction fee
     */
    BigDecimal getTransactionFee(String transactionType);
    
    /**
     * Update transaction fee
     */
    SystemConfig updateTransactionFee(String transactionType, BigDecimal newFee, User updatedBy);
    
    /**
     * Get processing fee
     */
    BigDecimal getProcessingFee(String serviceType);
    
    /**
     * Get all fees
     */
    Map<String, BigDecimal> getAllFees();
    
    // ========== OPERATIONAL PARAMETERS ==========
    
    /**
     * Get maximum failed login attempts
     */
    Integer getMaxFailedLoginAttempts();
    
    /**
     * Get session timeout duration
     */
    Integer getSessionTimeoutMinutes();
    
    /**
     * Get OTP validity duration
     */
    Integer getOTPValidityMinutes();
    
    /**
     * Get maximum concurrent sessions
     */
    Integer getMaxConcurrentSessions();
    
    /**
     * Get account lockout duration
     */
    Integer getAccountLockoutHours();
    
    // ========== SYSTEM MAINTENANCE ==========
    
    /**
     * Check if system is in maintenance mode
     */
    Boolean isMaintenanceMode();
    
    /**
     * Enable maintenance mode
     */
    SystemConfig enableMaintenanceMode(String reason, User enabledBy);
    
    /**
     * Disable maintenance mode
     */
    SystemConfig disableMaintenanceMode(User disabledBy);
    
    /**
     * Get system status configurations
     */
    Map<String, String> getSystemStatus();
    
    // ========== NOTIFICATION SETTINGS ==========
    
    /**
     * Get email notification settings
     */
    Map<String, Boolean> getEmailNotificationSettings();
    
    /**
     * Get SMS notification settings
     */
    Map<String, Boolean> getSMSNotificationSettings();
    
    /**
     * Update notification setting
     */
    SystemConfig updateNotificationSetting(String settingKey, Boolean enabled, User updatedBy);
    
    // ========== SECURITY CONFIGURATIONS ==========
    
    /**
     * Get password policy settings
     */
    Map<String, Object> getPasswordPolicySettings();
    
    /**
     * Update password policy
     */
    List<SystemConfig> updatePasswordPolicy(Map<String, Object> policySettings, User updatedBy);
    
    /**
     * Get encryption settings
     */
    Map<String, String> getEncryptionSettings();
    
    /**
     * Get audit log retention period
     */
    Integer getAuditLogRetentionDays();
    
    // ========== BUSINESS RULES ==========
    
    /**
     * Get business rule configuration
     */
    String getBusinessRule(String ruleKey);
    
    /**
     * Update business rule
     */
    SystemConfig updateBusinessRule(String ruleKey, String ruleValue, User updatedBy);
    
    /**
     * Get all business rules
     */
    Map<String, String> getAllBusinessRules();
    
    /**
     * Validate business rule
     */
    boolean validateBusinessRule(String ruleKey, String ruleValue);
    
    // ========== CONFIGURATION VALIDATION ==========
    
    /**
     * Validate configuration value format
     */
    boolean validateConfigValue(String configKey, String configValue);
    
    /**
     * Validate interest rate range
     */
    boolean validateInterestRate(BigDecimal rate);
    
    /**
     * Validate transaction limit
     */
    boolean validateTransactionLimit(BigDecimal limit);
    
    /**
     * Get validation rules for configuration
     */
    Map<String, String> getValidationRules(String configKey);
    
    // ========== CONFIGURATION HISTORY ==========
    
    /**
     * Get configuration change history
     */
    List<Map<String, Object>> getConfigurationHistory(String configKey);
    
    /**
     * Get recent configuration changes
     */
    List<Map<String, Object>> getRecentConfigurationChanges(int limit);
    
    /**
     * Rollback configuration to previous value
     */
    SystemConfig rollbackConfiguration(String configKey, User rolledBackBy);
    
    // ========== CONFIGURATION SEARCH & FILTERING ==========
    
    /**
     * Search configurations by keyword
     */
    List<SystemConfig> searchConfigurations(String keyword);
    
    /**
     * Filter configurations by multiple criteria
     */
    List<SystemConfig> filterConfigurations(ConfigCategory category, ConfigStatus status, String searchTerm);
    
    /**
     * Get configurations modified within date range
     */
    List<SystemConfig> getConfigurationsModifiedBetween(java.time.LocalDateTime startDate, 
                                                        java.time.LocalDateTime endDate);
    
    // ========== CONFIGURATION ANALYTICS ==========
    
    /**
     * Get configuration usage statistics
     */
    Map<String, Object> getConfigurationStatistics();
    
    /**
     * Get most frequently changed configurations
     */
    List<Map<String, Object>> getMostChangedConfigurations(int limit);
    
    /**
     * Get configuration change frequency report
     */
    Map<String, Object> getChangeFrequencyReport();
    
    // ========== CONFIGURATION IMPORT/EXPORT ==========
    
    /**
     * Export configurations to JSON
     */
    String exportConfigurations(List<String> configKeys);
    
    /**
     * Import configurations from JSON
     */
    List<SystemConfig> importConfigurations(String jsonConfig, User importedBy);
    
    /**
     * Backup all configurations
     */
    String backupAllConfigurations();
    
    /**
     * Restore configurations from backup
     */
    List<SystemConfig> restoreConfigurationsFromBackup(String backupData, User restoredBy);
    
    // ========== CONFIGURATION MONITORING ==========
    
    /**
     * Check for configuration inconsistencies
     */
    List<String> checkConfigurationConsistency();
    
    /**
     * Validate all configurations
     */
    Map<String, Boolean> validateAllConfigurations();
    
    /**
     * Get configuration health status
     */
    Map<String, Object> getConfigurationHealthStatus();
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Check if configuration exists
     */
    boolean configurationExists(String configKey);
    
    /**
     * Check if user can modify configuration
     */
    boolean canModifyConfiguration(String configKey, User user);
    
    /**
     * Get default value for configuration
     */
    String getDefaultValue(String configKey);
    
    /**
     * Refresh configuration cache
     */
    void refreshConfigurationCache();
    
    /**
     * Get configuration categories
     */
    List<ConfigCategory> getAvailableCategories();
}