package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.AuditLog;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Beneficiary;
import com.bank.online_web_bank.enums.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * AuditLogService - University Level Interface
 * Handles audit logging for banking compliance and security
 * Provides comprehensive logging for all critical banking operations
 */
public interface AuditLogService {
    
    // ========== CORE AUDIT OPERATIONS ==========
    
    /**
     * Create a general audit log entry
     */
    AuditLog createAuditLog(User user, String action, String details, String ipAddress);
    
    /**
     * Save audit log to database
     */
    AuditLog saveAuditLog(AuditLog auditLog);
    
    // ========== USER OPERATIONS LOGGING ==========
    
    /**
     * Log user registration
     */
    void logUserRegistration(User user, String ipAddress);
    
    /**
     * Log user login attempt
     */
    void logUserLogin(User user, String ipAddress, boolean successful);
    
    /**
     * Log user logout
     */
    void logUserLogout(User user, String ipAddress);
    
    /**
     * Log password change
     */
    void logPasswordChange(User user, String ipAddress);
    
    /**
     * Log profile update
     */
    void logProfileUpdate(User user, String changedFields, String ipAddress);
    
    /**
     * Log role change
     */
    void logRoleChange(User targetUser, String oldRole, String newRole, User performedBy, String ipAddress);
    
    // ========== ACCOUNT OPERATIONS LOGGING ==========
    
    /**
     * Log account creation
     */
    void logAccountCreated(Account account, User createdBy, String ipAddress);
    
    /**
     * Log account status change
     */
    void logAccountStatusChanged(Account account, AccountStatus oldStatus, 
                               AccountStatus newStatus, String reason, User changedBy, String ipAddress);
    
    /**
     * Log account balance credit
     */
    void logAccountCredited(Account account, BigDecimal amount, String description, 
                          User processedBy, String ipAddress);
    
    /**
     * Log account balance debit
     */
    void logAccountDebited(Account account, BigDecimal amount, String description, 
                         User processedBy, String ipAddress);
    
    /**
     * Log account update
     */
    void logAccountUpdated(Account account, String changedFields, User updatedBy, String ipAddress);
    
    // ========== TRANSACTION OPERATIONS LOGGING ==========
    
    /**
     * Log transaction creation
     */
    void logTransactionCreated(Transaction transaction, User initiatedBy, String ipAddress);
    
    /**
     * Log transaction status change
     */
    void logTransactionStatusChanged(Transaction transaction, String oldStatus, 
                                   String newStatus, String reason, User changedBy, String ipAddress);
    
    /**
     * Log failed transaction
     */
    void logTransactionFailed(Long accountId, BigDecimal amount, String reason, 
                            User attemptedBy, String ipAddress);
    
    // ========== BENEFICIARY OPERATIONS LOGGING ==========
    
    /**
     * Log beneficiary addition
     */
    void logBeneficiaryAdded(Beneficiary beneficiary, User addedBy, String ipAddress);
    
    /**
     * Log beneficiary update
     */
    void logBeneficiaryUpdated(Beneficiary beneficiary, String changedFields, User updatedBy, String ipAddress);
    
    /**
     * Log beneficiary deletion
     */
    void logBeneficiaryDeleted(Beneficiary beneficiary, User deletedBy, String ipAddress);
    
    // ========== SECURITY OPERATIONS LOGGING ==========
    
    /**
     * Log failed login attempt
     */
    void logFailedLoginAttempt(String email, String reason, String ipAddress);
    
    /**
     * Log account lockout
     */
    void logAccountLockout(User user, String reason, String ipAddress);
    
    /**
     * Log suspicious activity
     */
    void logSuspiciousActivity(User user, String activity, String details, String ipAddress);
    
    /**
     * Log unauthorized access attempt
     */
    void logUnauthorizedAccess(String resource, User attemptedBy, String ipAddress);
    
    // ========== SYSTEM OPERATIONS LOGGING ==========
    
    /**
     * Log system configuration changes
     */
    void logSystemConfigChange(String configKey, String oldValue, String newValue, 
                             User changedBy, String ipAddress);
    
    /**
     * Log system maintenance events
     */
    void logSystemMaintenance(String eventType, String details, User performedBy, String ipAddress);
    
    // ========== AUDIT LOG RETRIEVAL ==========
    
    /**
     * Get audit logs by user
     */
    List<AuditLog> getAuditLogsByUser(User user);
    
    /**
     * Get audit logs by user with pagination
     */
    Page<AuditLog> getAuditLogsByUser(User user, Pageable pageable);
    
    /**
     * Get audit logs by date range
     */
    List<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get audit logs by action type
     */
    List<AuditLog> getAuditLogsByAction(String action);
    
    /**
     * Get recent audit logs
     */
    List<AuditLog> getRecentAuditLogs(int limit);
    
    /**
     * Search audit logs with filters
     */
    List<AuditLog> searchAuditLogs(User user, String action, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get all audit logs with pagination
     */
    Page<AuditLog> getAllAuditLogs(Pageable pageable);
    
    // ========== REPORTING & ANALYTICS ==========
    
    /**
     * Count audit logs by user
     */
    Long countAuditLogsByUser(User user);
    
    /**
     * Count audit logs by action
     */
    Long countAuditLogsByAction(String action);
    
    /**
     * Get audit log statistics
     */
    // Map<String, Object> getAuditLogStatistics();
    
    // ========== CLEANUP OPERATIONS ==========
    
    /**
     * Clean up old audit logs (for compliance with data retention policies)
     */
    void cleanupOldAuditLogs(int retentionDays);
    
    /**
     * Archive audit logs older than specified days
     */
    void archiveOldAuditLogs(int archiveDays);
}