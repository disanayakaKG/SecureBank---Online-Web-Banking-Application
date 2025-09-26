package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.entity.AuditLog;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Beneficiary;
import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.repository.AuditLogRepository;
import com.bank.online_web_bank.service.AuditLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * AuditLogServiceImpl - University Level Implementation
 * Comprehensive audit logging service for banking compliance and security
 * Handles all critical banking operations logging with proper error handling
 */
@Slf4j
@Service
@Transactional
public class AuditLogServiceImpl implements AuditLogService {
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    // ========== CORE AUDIT OPERATIONS ==========
    
    @Override
    public AuditLog createAuditLog(User user, String action, String details, String ipAddress) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setUser(user);
            auditLog.setAction(action);
            auditLog.setDetails(details);
            auditLog.setIpAddress(ipAddress);
            auditLog.setTimestamp(LocalDateTime.now());
            
            return auditLog;
        } catch (Exception e) {
            log.error("Error creating audit log: {}", e.getMessage());
            throw new RuntimeException("Failed to create audit log", e);
        }
    }
    
    @Override
    public AuditLog saveAuditLog(AuditLog auditLog) {
        try {
            return auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Error saving audit log: {}", e.getMessage());
            // Don't throw exception to avoid breaking business operations
            return auditLog;
        }
    }
    
    // ========== USER OPERATIONS LOGGING ==========
    
    @Override
    public void logUserRegistration(User user, String ipAddress) {
        try {
            String details = String.format("New user registered: %s, Role: %s", 
                user.getEmail(), user.getRole());
            
            AuditLog auditLog = createAuditLog(user, "USER_REGISTRATION", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("User registration logged for: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to log user registration: {}", e.getMessage());
        }
    }
    
    @Override
    public void logUserLogin(User user, String ipAddress, boolean successful) {
        try {
            String action = successful ? "USER_LOGIN_SUCCESS" : "USER_LOGIN_FAILED";
            String details = String.format("User: %s, Success: %s, Time: %s", 
                user.getEmail(), successful, LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(user, action, details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("User login logged for: {} - Success: {}", user.getEmail(), successful);
        } catch (Exception e) {
            log.error("Failed to log user login: {}", e.getMessage());
        }
    }
    
    @Override
    public void logUserLogout(User user, String ipAddress) {
        try {
            String details = String.format("User logged out: %s, Time: %s", 
                user.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(user, "USER_LOGOUT", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("User logout logged for: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to log user logout: {}", e.getMessage());
        }
    }
    
    @Override
    public void logPasswordChange(User user, String ipAddress) {
        try {
            String details = String.format("Password changed for user: %s, Time: %s", 
                user.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(user, "PASSWORD_CHANGE", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Password change logged for: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to log password change: {}", e.getMessage());
        }
    }
    
    @Override
    public void logProfileUpdate(User user, String changedFields, String ipAddress) {
        try {
            String details = String.format("Profile updated for user: %s, Changed fields: %s, Time: %s", 
                user.getEmail(), changedFields, LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(user, "PROFILE_UPDATE", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Profile update logged for: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to log profile update: {}", e.getMessage());
        }
    }
    
    @Override
    public void logRoleChange(User targetUser, String oldRole, String newRole, User performedBy, String ipAddress) {
        try {
            String details = String.format("Role changed for user: %s, From: %s, To: %s, By: %s, Time: %s", 
                targetUser.getEmail(), oldRole, newRole, performedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(performedBy, "ROLE_CHANGE", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Role change logged for: {} by: {}", targetUser.getEmail(), performedBy.getEmail());
        } catch (Exception e) {
            log.error("Failed to log role change: {}", e.getMessage());
        }
    }
    
    // ========== ACCOUNT OPERATIONS LOGGING ==========
    
    @Override
    public void logAccountCreated(Account account, User createdBy, String ipAddress) {
        try {
            String details = String.format("Account created: Number: %s, Type: %s, Owner: %s, By: %s, Time: %s", 
                account.getAccountNumber(), account.getAccountType(), 
                account.getUser().getEmail(), createdBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(createdBy, "ACCOUNT_CREATED", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Account creation logged: {}", account.getAccountNumber());
        } catch (Exception e) {
            log.error("Failed to log account creation: {}", e.getMessage());
        }
    }
    
    @Override
    public void logAccountStatusChanged(Account account, AccountStatus oldStatus, 
                                      AccountStatus newStatus, String reason, User changedBy, String ipAddress) {
        try {
            String details = String.format("Account status changed: Number: %s, From: %s, To: %s, Reason: %s, By: %s, Time: %s", 
                account.getAccountNumber(), oldStatus, newStatus, reason, 
                changedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(changedBy, "ACCOUNT_STATUS_CHANGE", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Account status change logged: {} - {} to {}", 
                account.getAccountNumber(), oldStatus, newStatus);
        } catch (Exception e) {
            log.error("Failed to log account status change: {}", e.getMessage());
        }
    }
    
    @Override
    public void logAccountCredited(Account account, BigDecimal amount, String description, 
                                 User processedBy, String ipAddress) {
        try {
            String details = String.format("Account credited: Number: %s, Amount: %s, Description: %s, By: %s, New Balance: %s, Time: %s", 
                account.getAccountNumber(), amount, description, processedBy.getEmail(), 
                account.getBalance(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(processedBy, "ACCOUNT_CREDITED", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Account credit logged: {} - Amount: {}", account.getAccountNumber(), amount);
        } catch (Exception e) {
            log.error("Failed to log account credit: {}", e.getMessage());
        }
    }
    
    @Override
    public void logAccountDebited(Account account, BigDecimal amount, String description, 
                                User processedBy, String ipAddress) {
        try {
            String details = String.format("Account debited: Number: %s, Amount: %s, Description: %s, By: %s, New Balance: %s, Time: %s", 
                account.getAccountNumber(), amount, description, processedBy.getEmail(), 
                account.getBalance(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(processedBy, "ACCOUNT_DEBITED", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Account debit logged: {} - Amount: {}", account.getAccountNumber(), amount);
        } catch (Exception e) {
            log.error("Failed to log account debit: {}", e.getMessage());
        }
    }
    
    @Override
    public void logAccountUpdated(Account account, String changedFields, User updatedBy, String ipAddress) {
        try {
            String details = String.format("Account updated: Number: %s, Changed fields: %s, By: %s, Time: %s", 
                account.getAccountNumber(), changedFields, updatedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(updatedBy, "ACCOUNT_UPDATED", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Account update logged: {}", account.getAccountNumber());
        } catch (Exception e) {
            log.error("Failed to log account update: {}", e.getMessage());
        }
    }
    
    // ========== TRANSACTION OPERATIONS LOGGING ==========
    
    @Override
    public void logTransactionCreated(Transaction transaction, User initiatedBy, String ipAddress) {
        try {
            String details = String.format("Transaction created: ID: %s, Type: %s, Amount: %s, From: %s, To: %s, By: %s, Time: %s", 
                transaction.getId(), transaction.getTransactionType(), transaction.getAmount(), 
                transaction.getFromAccount().getAccountNumber(), 
                transaction.getToAccount() != null ? transaction.getToAccount().getAccountNumber() : "N/A", 
                initiatedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(initiatedBy, "TRANSACTION_CREATED", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Transaction creation logged: {}", transaction.getId());
        } catch (Exception e) {
            log.error("Failed to log transaction creation: {}", e.getMessage());
        }
    }
    
    @Override
    public void logTransactionStatusChanged(Transaction transaction, String oldStatus, 
                                          String newStatus, String reason, User changedBy, String ipAddress) {
        try {
            String details = String.format("Transaction status changed: ID: %s, From: %s, To: %s, Reason: %s, By: %s, Time: %s", 
                transaction.getId(), oldStatus, newStatus, reason, changedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(changedBy, "TRANSACTION_STATUS_CHANGE", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Transaction status change logged: {} - {} to {}", 
                transaction.getId(), oldStatus, newStatus);
        } catch (Exception e) {
            log.error("Failed to log transaction status change: {}", e.getMessage());
        }
    }
    
    @Override
    public void logTransactionFailed(Long accountId, BigDecimal amount, String reason, 
                                   User attemptedBy, String ipAddress) {
        try {
            String details = String.format("Transaction failed: Account: %s, Amount: %s, Reason: %s, By: %s, Time: %s", 
                accountId, amount, reason, attemptedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(attemptedBy, "TRANSACTION_FAILED", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Transaction failure logged for account: {}", accountId);
        } catch (Exception e) {
            log.error("Failed to log transaction failure: {}", e.getMessage());
        }
    }
    
    // ========== BENEFICIARY OPERATIONS LOGGING ==========
    
    @Override
    public void logBeneficiaryAdded(Beneficiary beneficiary, User addedBy, String ipAddress) {
        try {
            String details = String.format("Beneficiary added: Name: %s, Account: %s, Type: %s, By: %s, Time: %s", 
                beneficiary.getBeneficiaryName(), beneficiary.getBeneficiaryAccountNumber(), 
                beneficiary.getBeneficiaryType(), addedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(addedBy, "BENEFICIARY_ADDED", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Beneficiary addition logged: {}", beneficiary.getBeneficiaryName());
        } catch (Exception e) {
            log.error("Failed to log beneficiary addition: {}", e.getMessage());
        }
    }
    
    @Override
    public void logBeneficiaryUpdated(Beneficiary beneficiary, String changedFields, User updatedBy, String ipAddress) {
        try {
            String details = String.format("Beneficiary updated: Name: %s, Account: %s, Changed fields: %s, By: %s, Time: %s", 
                beneficiary.getBeneficiaryName(), beneficiary.getBeneficiaryAccountNumber(), 
                changedFields, updatedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(updatedBy, "BENEFICIARY_UPDATED", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Beneficiary update logged: {}", beneficiary.getBeneficiaryName());
        } catch (Exception e) {
            log.error("Failed to log beneficiary update: {}", e.getMessage());
        }
    }
    
    @Override
    public void logBeneficiaryDeleted(Beneficiary beneficiary, User deletedBy, String ipAddress) {
        try {
            String details = String.format("Beneficiary deleted: Name: %s, Account: %s, By: %s, Time: %s", 
                beneficiary.getBeneficiaryName(), beneficiary.getBeneficiaryAccountNumber(), 
                deletedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(deletedBy, "BENEFICIARY_DELETED", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("Beneficiary deletion logged: {}", beneficiary.getBeneficiaryName());
        } catch (Exception e) {
            log.error("Failed to log beneficiary deletion: {}", e.getMessage());
        }
    }
    
    // ========== SECURITY OPERATIONS LOGGING ==========
    
    @Override
    public void logFailedLoginAttempt(String email, String reason, String ipAddress) {
        try {
            String details = String.format("Failed login attempt: Email: %s, Reason: %s, Time: %s", 
                email, reason, LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(null, "FAILED_LOGIN_ATTEMPT", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.warn("Failed login attempt logged for: {}", email);
        } catch (Exception e) {
            log.error("Failed to log failed login attempt: {}", e.getMessage());
        }
    }
    
    @Override
    public void logAccountLockout(User user, String reason, String ipAddress) {
        try {
            String details = String.format("Account locked out: Email: %s, Reason: %s, Time: %s", 
                user.getEmail(), reason, LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(user, "ACCOUNT_LOCKOUT", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.warn("Account lockout logged for: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to log account lockout: {}", e.getMessage());
        }
    }
    
    @Override
    public void logSuspiciousActivity(User user, String activity, String details, String ipAddress) {
        try {
            String auditDetails = String.format("Suspicious activity: User: %s, Activity: %s, Details: %s, Time: %s", 
                user != null ? user.getEmail() : "Unknown", activity, details, LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(user, "SUSPICIOUS_ACTIVITY", auditDetails, ipAddress);
            saveAuditLog(auditLog);
            
            log.warn("Suspicious activity logged for: {}", user != null ? user.getEmail() : "Unknown");
        } catch (Exception e) {
            log.error("Failed to log suspicious activity: {}", e.getMessage());
        }
    }
    
    @Override
    public void logUnauthorizedAccess(String resource, User attemptedBy, String ipAddress) {
        try {
            String details = String.format("Unauthorized access attempt: Resource: %s, User: %s, Time: %s", 
                resource, attemptedBy != null ? attemptedBy.getEmail() : "Unknown", LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(attemptedBy, "UNAUTHORIZED_ACCESS", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.warn("Unauthorized access logged for resource: {}", resource);
        } catch (Exception e) {
            log.error("Failed to log unauthorized access: {}", e.getMessage());
        }
    }
    
    // ========== SYSTEM OPERATIONS LOGGING ==========
    
    @Override
    public void logSystemConfigChange(String configKey, String oldValue, String newValue, 
                                    User changedBy, String ipAddress) {
        try {
            String details = String.format("System config changed: Key: %s, From: %s, To: %s, By: %s, Time: %s", 
                configKey, oldValue, newValue, changedBy.getEmail(), LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(changedBy, "SYSTEM_CONFIG_CHANGE", details, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("System config change logged: {}", configKey);
        } catch (Exception e) {
            log.error("Failed to log system config change: {}", e.getMessage());
        }
    }
    
    @Override
    public void logSystemMaintenance(String eventType, String details, User performedBy, String ipAddress) {
        try {
            String auditDetails = String.format("System maintenance: Event: %s, Details: %s, By: %s, Time: %s", 
                eventType, details, performedBy != null ? performedBy.getEmail() : "System", LocalDateTime.now());
            
            AuditLog auditLog = createAuditLog(performedBy, "SYSTEM_MAINTENANCE", auditDetails, ipAddress);
            saveAuditLog(auditLog);
            
            log.info("System maintenance logged: {}", eventType);
        } catch (Exception e) {
            log.error("Failed to log system maintenance: {}", e.getMessage());
        }
    }
    
    // ========== AUDIT LOG RETRIEVAL ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByUser(User user) {
        try {
            return auditLogRepository.findByUserOrderByTimestampDesc(user);
        } catch (Exception e) {
            log.error("Error retrieving audit logs by user: {}", e.getMessage());
            return List.of();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByUser(User user, Pageable pageable) {
        try {
            return auditLogRepository.findByUserOrderByTimestampDesc(user, pageable);
        } catch (Exception e) {
            log.error("Error retrieving paginated audit logs by user: {}", e.getMessage());
            return Page.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            return auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(startDate, endDate);
        } catch (Exception e) {
            log.error("Error retrieving audit logs by date range: {}", e.getMessage());
            return List.of();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByAction(String action) {
        try {
            return auditLogRepository.findByActionContainingIgnoreCase(action);
        } catch (Exception e) {
            log.error("Error retrieving audit logs by action: {}", e.getMessage());
            return List.of();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getRecentAuditLogs(int limit) {
        try {
            if (limit <= 10) {
                return auditLogRepository.findTop10ByOrderByTimestampDesc();
            } else if (limit <= 50) {
                return auditLogRepository.findTop50ByOrderByTimestampDesc();
            } else {
                return auditLogRepository.findTop100ByOrderByTimestampDesc();
            }
        } catch (Exception e) {
            log.error("Error retrieving recent audit logs: {}", e.getMessage());
            return List.of();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> searchAuditLogs(User user, String action, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            return auditLogRepository.findWithFilters(user, action, startDate, endDate);
        } catch (Exception e) {
            log.error("Error searching audit logs: {}", e.getMessage());
            return List.of();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getAllAuditLogs(Pageable pageable) {
        try {
            return auditLogRepository.findAllByOrderByTimestampDesc(pageable);
        } catch (Exception e) {
            log.error("Error retrieving all audit logs: {}", e.getMessage());
            return Page.empty();
        }
    }
    
    // ========== REPORTING & ANALYTICS ==========
    
    @Override
    @Transactional(readOnly = true)
    public Long countAuditLogsByUser(User user) {
        try {
            return auditLogRepository.countByUser(user);
        } catch (Exception e) {
            log.error("Error counting audit logs by user: {}", e.getMessage());
            return 0L;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long countAuditLogsByAction(String action) {
        try {
            return auditLogRepository.countByAction(action);
        } catch (Exception e) {
            log.error("Error counting audit logs by action: {}", e.getMessage());
            return 0L;
        }
    }
    
    // ========== CLEANUP OPERATIONS ==========
    
    @Override
    @Transactional
    public void cleanupOldAuditLogs(int retentionDays) {
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(retentionDays);
            List<AuditLog> oldLogs = auditLogRepository.findByTimestampBeforeOrderByTimestampDesc(cutoffDate);
            
            if (!oldLogs.isEmpty()) {
                auditLogRepository.deleteAll(oldLogs);
                log.info("Cleaned up {} audit logs older than {} days", oldLogs.size(), retentionDays);
            }
        } catch (Exception e) {
            log.error("Error cleaning up old audit logs: {}", e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public void archiveOldAuditLogs(int archiveDays) {
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(archiveDays);
            List<AuditLog> oldLogs = auditLogRepository.findByTimestampBeforeOrderByTimestampDesc(cutoffDate);
            
            if (!oldLogs.isEmpty()) {
                // In a real implementation, you would export these to an archive system
                log.info("Found {} audit logs to archive older than {} days", oldLogs.size(), archiveDays);
                // Implementation would depend on your archiving strategy (file export, separate DB, etc.)
            }
        } catch (Exception e) {
            log.error("Error archiving old audit logs: {}", e.getMessage());
        }
    }
}