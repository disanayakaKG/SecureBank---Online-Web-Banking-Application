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

public interface AuditLogService {
    
    // ========== CORE AUDIT OPERATIONS ==========
    
    AuditLog createAuditLog(User user, String action, String details, String ipAddress);

    AuditLog saveAuditLog(AuditLog auditLog);
    
    // ========== USER OPERATIONS LOGGING ==========

    void logUserRegistration(User user, String ipAddress);

    void logUserLogin(User user, String ipAddress, boolean successful);

    void logUserLogout(User user, String ipAddress);

    void logPasswordChange(User user, String ipAddress);

    void logProfileUpdate(User user, String changedFields, String ipAddress);

    void logRoleChange(User targetUser, String oldRole, String newRole, User performedBy, String ipAddress);
    
    // ========== ACCOUNT OPERATIONS LOGGING ==========

    void logAccountCreated(Account account, User createdBy, String ipAddress);

    void logAccountStatusChanged(Account account, AccountStatus oldStatus, 
                               AccountStatus newStatus, String reason, User changedBy, String ipAddress);

    void logAccountCredited(Account account, BigDecimal amount, String description, 
                          User processedBy, String ipAddress);
    
    void logAccountDebited(Account account, BigDecimal amount, String description, 
                         User processedBy, String ipAddress);
    
    void logAccountUpdated(Account account, String changedFields, User updatedBy, String ipAddress);
    
    // ========== TRANSACTION OPERATIONS LOGGING ==========

    void logTransactionCreated(Transaction transaction, User initiatedBy, String ipAddress);
    
    void logTransactionStatusChanged(Transaction transaction, String oldStatus, 
                                   String newStatus, String reason, User changedBy, String ipAddress);

    void logTransactionFailed(Long accountId, BigDecimal amount, String reason, 
                            User attemptedBy, String ipAddress);
    
    // ========== BENEFICIARY OPERATIONS LOGGING ==========
    
    void logBeneficiaryAdded(Beneficiary beneficiary, User addedBy, String ipAddress);
    
    void logBeneficiaryUpdated(Beneficiary beneficiary, String changedFields, User updatedBy, String ipAddress);
    
    void logBeneficiaryDeleted(Beneficiary beneficiary, User deletedBy, String ipAddress);
    
    // ========== SECURITY OPERATIONS LOGGING ==========

    void logFailedLoginAttempt(String email, String reason, String ipAddress);
    
    void logAccountLockout(User user, String reason, String ipAddress);
    
    void logSuspiciousActivity(User user, String activity, String details, String ipAddress);
    
    void logUnauthorizedAccess(String resource, User attemptedBy, String ipAddress);
    
    // ========== SYSTEM OPERATIONS LOGGING ==========
    
    void logSystemConfigChange(String configKey, String oldValue, String newValue, 
                             User changedBy, String ipAddress);

    void logSystemMaintenance(String eventType, String details, User performedBy, String ipAddress);
    
    // ========== AUDIT LOG RETRIEVAL ==========
    
    List<AuditLog> getAuditLogsByUser(User user);
    
    Page<AuditLog> getAuditLogsByUser(User user, Pageable pageable);

    List<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    List<AuditLog> getAuditLogsByAction(String action);
    
    List<AuditLog> getRecentAuditLogs(int limit);
    
    List<AuditLog> searchAuditLogs(User user, String action, LocalDateTime startDate, LocalDateTime endDate);

    Page<AuditLog> getAllAuditLogs(Pageable pageable);
    
    // ========== REPORTING & ANALYTICS ==========
    
    Long countAuditLogsByUser(User user);

    Long countAuditLogsByAction(String action);
    
    // ========== CLEANUP OPERATIONS ==========
    
    void cleanupOldAuditLogs(int retentionDays);
    
    void archiveOldAuditLogs(int archiveDays);
}