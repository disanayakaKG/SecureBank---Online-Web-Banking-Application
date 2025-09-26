package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Loan;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.Notification;
import com.bank.online_web_bank.repository.NotificationRepository;
import com.bank.online_web_bank.service.NotificationService;
import com.bank.online_web_bank.service.AuditLogService;
import com.bank.online_web_bank.mapper.NotificationMapper;
import com.bank.online_web_bank.exception.custom.NotificationException;
import com.bank.online_web_bank.enums.NotificationType;
import com.bank.online_web_bank.enums.NotificationChannel;
import com.bank.online_web_bank.enums.NotificationStatus;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * NotificationServiceImpl - University Level Implementation
 * Minimal notification service with basic email, SMS, and in-app messaging
 */
@Slf4j
@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private AuditLogService auditLogService;
    
    // In-memory storage for university demo
    private final Map<String, Map<String, Object>> notificationTemplates = new ConcurrentHashMap<>();
    private final Map<Long, Map<String, Boolean>> userPreferences = new ConcurrentHashMap<>();
    private final List<Map<String, Object>> scheduledNotifications = new ArrayList<>();
    
    // Validation patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^(\\+94|0)[1-9][0-9]{8}$" // Sri Lankan mobile format
    );
    
    // ========== EMAIL NOTIFICATIONS ==========
    
    @Override
    public boolean sendEmailNotification(String toEmail, String subject, String message) {
        try {
            if (!isValidEmail(toEmail)) {
                throw new NotificationException("Invalid email address: " + toEmail);
            }
            
            log.info("Sending email to: {} - Subject: {}", toEmail, subject);
            
            // Simulate email sending (in production, integrate with email service)
            Thread.sleep(100); // Simulate processing time
            
            // Log the email attempt
            log.info("EMAIL SENT: To={}, Subject={}, Message={}", toEmail, subject, message);
            
            return true;
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean sendEmailWithTemplate(String toEmail, String templateName, Map<String, Object> templateData) {
        try {
            Map<String, String> template = getNotificationTemplate(templateName);
            if (template == null) {
                throw new NotificationException("Template not found: " + templateName);
            }
            
            String subject = formatNotificationMessage(template.get("subject"), templateData);
            String message = formatNotificationMessage(template.get("content"), templateData);
            
            return sendEmailNotification(toEmail, subject, message);
        } catch (Exception e) {
            log.error("Failed to send templated email: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public void sendBulkEmailNotifications(List<String> recipients, String subject, String message) {
        for (String recipient : recipients) {
            try {
                sendEmailNotification(recipient, subject, message);
            } catch (Exception e) {
                log.warn("Failed to send bulk email to {}: {}", recipient, e.getMessage());
            }
        }
    }
    
    @Override
    public boolean sendEmailWithAttachment(String toEmail, String subject, String message, List<String> attachmentPaths) {
        // Simplified implementation - just log attachments
        log.info("Sending email with attachments: {} files", attachmentPaths.size());
        return sendEmailNotification(toEmail, subject, message);
    }
    
    // ========== SMS NOTIFICATIONS ==========
    
    @Override
    public boolean sendSMSNotification(String phoneNumber, String message) {
        try {
            if (!isValidPhoneNumber(phoneNumber)) {
                throw new NotificationException("Invalid phone number: " + phoneNumber);
            }
            
            log.info("Sending SMS to: {} - Message: {}", phoneNumber, message);
            
            // Simulate SMS sending (in production, integrate with SMS gateway)
            Thread.sleep(50);
            
            log.info("SMS SENT: To={}, Message={}", phoneNumber, message);
            return true;
        } catch (Exception e) {
            log.error("Failed to send SMS: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean sendSMSWithTemplate(String phoneNumber, String templateName, Map<String, Object> templateData) {
        Map<String, String> template = getNotificationTemplate(templateName);
        if (template == null) {
            return false;
        }
        
        String message = formatNotificationMessage(template.get("content"), templateData);
        return sendSMSNotification(phoneNumber, message);
    }
    
    @Override
    public void sendBulkSMSNotifications(List<String> phoneNumbers, String message) {
        for (String phoneNumber : phoneNumbers) {
            try {
                sendSMSNotification(phoneNumber, message);
            } catch (Exception e) {
                log.warn("Failed to send bulk SMS to {}: {}", phoneNumber, e.getMessage());
            }
        }
    }
    
    @Override
    public boolean sendOTPSMS(String phoneNumber, String otp) {
        String message = "Your OTP for bank transaction is: " + otp + ". Valid for 5 minutes.";
        return sendSMSNotification(phoneNumber, message);
    }
    
    // ========== PUSH NOTIFICATIONS ==========
    
    @Override
    public boolean sendPushNotification(User user, String title, String message) {
        try {
            log.info("Sending push notification to user: {} - Title: {}", user.getEmail(), title);
            
            // Create in-app notification as fallback
            createInAppNotification(user, title, message, "PUSH");
            
            return true;
        } catch (Exception e) {
            log.error("Failed to send push notification: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public void sendBulkPushNotifications(List<User> users, String title, String message) {
        for (User user : users) {
            sendPushNotification(user, title, message);
        }
    }
    
    @Override
    public boolean sendPushNotificationWithData(User user, String title, String message, Map<String, Object> data) {
        log.info("Sending push notification with data: {}", data);
        return sendPushNotification(user, title, message);
    }
    
    // ========== IN-APP NOTIFICATIONS ==========
    
    @Override
    public void createInAppNotification(User user, String title, String message, String type) {
        try {
            Notification notification = Notification.builder()
                    .user(user)
                    .title(title)
                    .message(message)
                    .type(NotificationType.valueOf(type.toUpperCase()))
                    .channel(NotificationChannel.IN_APP)
                    .status(NotificationStatus.SENT)
                    .isRead(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            
            notificationRepository.save(notification);
            log.info("In-app notification created for user: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("Failed to create in-app notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void markNotificationAsRead(Long notificationId, User user) {
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (notificationOpt.isPresent()) {
                Notification notification = notificationOpt.get();
                if (notification.getUser().getUserId().equals(user.getUserId())) {
                    notification.setIsRead(true);
                    notification.setReadAt(LocalDateTime.now());
                    notificationRepository.save(notification);
                }
            }
        } catch (Exception e) {
            log.error("Failed to mark notification as read: {}", e.getMessage());
        }
    }
    
    @Override
    public List<Map<String, Object>> getUnreadNotifications(User user) {
        try {
            List<Notification> notifications = notificationRepository.findByUserAndIsReadOrderByCreatedAtDesc(user, false);
            return notifications.stream()
                    .map(NotificationMapper::toMap)
                    .toList();
        } catch (Exception e) {
            log.error("Failed to get unread notifications: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Map<String, Object>> getNotificationHistory(User user, int limit) {
        try {
            List<Notification> notifications = notificationRepository.findTop10ByUserOrderByCreatedAtDesc(user);
            return notifications.stream()
                    .limit(limit)
                    .map(NotificationMapper::toMap)
                    .toList();
        } catch (Exception e) {
            log.error("Failed to get notification history: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ========== TRANSACTION NOTIFICATIONS ==========
    
    @Override
    public void notifyTransactionSuccess(Transaction transaction) {
        try {
            User user = transaction.getInitiatedBy();
            if (user != null) {
                String message = String.format("Transaction %s completed successfully. Amount: LKR %s", 
                    transaction.getTransactionReference(), transaction.getAmount());
                
                createInAppNotification(user, "Transaction Successful", message, "TRANSACTION");
                
                if (isNotificationEnabled(user, "SMS_TRANSACTION")) {
                    sendSMSNotification(user.getPhoneNumber(), message);
                }
            }
        } catch (Exception e) {
            log.error("Failed to send transaction success notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyTransactionFailure(User user, String transactionType, BigDecimal amount, String reason) {
        try {
            String message = String.format("%s of LKR %s failed. Reason: %s", 
                transactionType, amount, reason);
            
            createInAppNotification(user, "Transaction Failed", message, "TRANSACTION");
            
            if (isNotificationEnabled(user, "SMS_TRANSACTION")) {
                sendSMSNotification(user.getPhoneNumber(), message);
            }
        } catch (Exception e) {
            log.error("Failed to send transaction failure notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyLowBalance(Account account) {
        try {
            String message = String.format("Your account %s has low balance: LKR %s", 
                account.getAccountNumber(), account.getBalance());
            
            createInAppNotification(account.getUser(), "Low Balance Alert", message, "ACCOUNT");
            
            if (isNotificationEnabled(account.getUser(), "SMS_ALERTS")) {
                sendSMSNotification(account.getUser().getPhoneNumber(), message);
            }
        } catch (Exception e) {
            log.error("Failed to send low balance notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyHighValueTransaction(Transaction transaction) {
        try {
            String message = String.format("High value transaction alert: LKR %s - %s", 
                transaction.getAmount(), transaction.getDescription());
            
            if (transaction.getFromAccount() != null) {
                createInAppNotification(transaction.getFromAccount().getUser(), 
                    "High Value Transaction", message, "SECURITY");
            }
        } catch (Exception e) {
            log.error("Failed to send high value transaction notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void sendDailyTransactionSummary(User user) {
        try {
            String message = "Your daily transaction summary is ready. Check your account for details.";
            createInAppNotification(user, "Daily Summary", message, "SUMMARY");
            
            if (isNotificationEnabled(user, "EMAIL_SUMMARY")) {
                sendEmailNotification(user.getEmail(), "Daily Transaction Summary", message);
            }
        } catch (Exception e) {
            log.error("Failed to send daily summary: {}", e.getMessage());
        }
    }
    
    // ========== ACCOUNT NOTIFICATIONS ==========
    
    @Override
    public void notifyAccountCreation(Account account) {
        try {
            String message = String.format("Your new %s account %s has been created successfully.", 
                account.getAccountType(), account.getAccountNumber());
            
            createInAppNotification(account.getUser(), "Account Created", message, "ACCOUNT");
            sendEmailNotification(account.getUser().getEmail(), "New Account Created", message);
        } catch (Exception e) {
            log.error("Failed to send account creation notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyAccountStatusChange(Account account, String oldStatus, String newStatus) {
        try {
            String message = String.format("Your account %s status changed from %s to %s", 
                account.getAccountNumber(), oldStatus, newStatus);
            
            createInAppNotification(account.getUser(), "Account Status Update", message, "ACCOUNT");
        } catch (Exception e) {
            log.error("Failed to send account status notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyAccountClosure(Account account, String reason) {
        String message = String.format("Your account %s has been closed. Reason: %s", 
            account.getAccountNumber(), reason);
        createInAppNotification(account.getUser(), "Account Closed", message, "ACCOUNT");
    }
    
    @Override
    public void notifyAccountActivation(Account account) {
        String message = String.format("Your account %s has been activated successfully.", 
            account.getAccountNumber());
        createInAppNotification(account.getUser(), "Account Activated", message, "ACCOUNT");
    }
    
    @Override
    public void notifyAccountMaintenance(Account account, String maintenanceType, LocalDate scheduledDate) {
        String message = String.format("Scheduled maintenance for your account on %s: %s", 
            scheduledDate, maintenanceType);
        createInAppNotification(account.getUser(), "Account Maintenance", message, "MAINTENANCE");
    }
    
    // ========== LOAN NOTIFICATIONS ==========
    
    @Override
    public void notifyLoanApplication(Loan loan) {
        try {
            String message = String.format("Your loan application %s has been submitted for review.", 
                loan.getLoanNumber());
            
            User user = getUserById(loan.getCustomerId());
            if (user != null) {
                createInAppNotification(user, "Loan Application Submitted", message, "LOAN");
                sendEmailNotification(user.getEmail(), "Loan Application Received", message);
            }
        } catch (Exception e) {
            log.error("Failed to send loan application notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyLoanApproval(Loan loan) {
        try {
            String message = String.format("Congratulations! Your loan %s for LKR %s has been approved.", 
                loan.getLoanNumber(), loan.getPrincipalAmount());
            
            User user = getUserById(loan.getCustomerId());
            if (user != null) {
                createInAppNotification(user, "Loan Approved", message, "LOAN");
                sendEmailNotification(user.getEmail(), "Loan Approval Notification", message);
            }
        } catch (Exception e) {
            log.error("Failed to send loan approval notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyLoanRejection(Loan loan, String reason) {
        String message = String.format("Your loan application %s has been rejected. Reason: %s", 
            loan.getLoanNumber(), reason);
        
        User user = getUserById(loan.getCustomerId());
        if (user != null) {
            createInAppNotification(user, "Loan Rejected", message, "LOAN");
        }
    }
    
    @Override
    public void notifyLoanDisbursement(Loan loan) {
        String message = String.format("Your loan %s has been disbursed. Amount: LKR %s", 
            loan.getLoanNumber(), loan.getPrincipalAmount());
        
        User user = getUserById(loan.getCustomerId());
        if (user != null) {
            createInAppNotification(user, "Loan Disbursed", message, "LOAN");
        }
    }
    
    @Override
    public void notifyEMIDue(Loan loan, LocalDate dueDate) {
        String message = String.format("EMI due for loan %s on %s. Amount: LKR %s", 
            loan.getLoanNumber(), dueDate, loan.getEmiAmount());
        
        User user = getUserById(loan.getCustomerId());
        if (user != null) {
            createInAppNotification(user, "EMI Due Reminder", message, "LOAN");
        }
    }
    
    @Override
    public void notifyEMIOverdue(Loan loan, int daysPastDue) {
        String message = String.format("EMI overdue for loan %s by %d days. Amount: LKR %s", 
            loan.getLoanNumber(), daysPastDue, loan.getEmiAmount());
        
        User user = getUserById(loan.getCustomerId());
        if (user != null) {
            createInAppNotification(user, "EMI Overdue Alert", message, "LOAN");
        }
    }
    
    @Override
    public void notifyEMIPayment(Loan loan, BigDecimal paidAmount) {
        String message = String.format("EMI payment received for loan %s. Amount: LKR %s", 
            loan.getLoanNumber(), paidAmount);
        
        User user = getUserById(loan.getCustomerId());
        if (user != null) {
            createInAppNotification(user, "EMI Payment Received", message, "LOAN");
        }
    }
    
    @Override
    public void notifyLoanClosure(Loan loan) {
        String message = String.format("Your loan %s has been closed successfully.", 
            loan.getLoanNumber());
        
        User user = getUserById(loan.getCustomerId());
        if (user != null) {
            createInAppNotification(user, "Loan Closed", message, "LOAN");
        }
    }
    
    // ========== SECURITY NOTIFICATIONS ==========
    
    @Override
    public void notifyLogin(User user, String deviceInfo, String ipAddress) {
        String message = String.format("Login detected from %s (IP: %s)", deviceInfo, ipAddress);
        createInAppNotification(user, "Login Alert", message, "SECURITY");
    }
    
    @Override
    public void notifySuspiciousActivity(User user, String activityType, String details) {
        String message = String.format("Suspicious activity detected: %s - %s", activityType, details);
        createInAppNotification(user, "Security Alert", message, "SECURITY");
    }
    
    @Override
    public void notifyPasswordChange(User user) {
        String message = "Your password has been changed successfully.";
        createInAppNotification(user, "Password Changed", message, "SECURITY");
    }
    
    @Override
    public void notifyAccountLockout(User user, String reason) {
        String message = String.format("Your account has been locked. Reason: %s", reason);
        createInAppNotification(user, "Account Locked", message, "SECURITY");
    }
    
    @Override
    public void notifySecurityBreach(User user, String breachType) {
        String message = String.format("Security breach detected: %s. Please contact support immediately.", breachType);
        createInAppNotification(user, "Security Breach Alert", message, "SECURITY");
    }
    
    @Override
    public void notifyDeviceRegistration(User user, String deviceInfo) {
        String message = String.format("New device registered: %s", deviceInfo);
        createInAppNotification(user, "Device Registered", message, "SECURITY");
    }
    
    // ========== NOTIFICATION PREFERENCES ==========
    
    @Override
    public void updateNotificationPreferences(User user, Map<String, Boolean> preferences) {
        userPreferences.put(user.getUserId(), new HashMap<>(preferences));
        log.info("Updated notification preferences for user: {}", user.getEmail());
    }
    
    @Override
    public Map<String, Boolean> getUserNotificationPreferences(User user) {
        return userPreferences.getOrDefault(user.getUserId(), getDefaultPreferences());
    }
    
    @Override
    public boolean isNotificationEnabled(User user, String notificationType) {
        Map<String, Boolean> preferences = getUserNotificationPreferences(user);
        return preferences.getOrDefault(notificationType, true);
    }
    
    @Override
    public void unsubscribeUser(User user, String notificationType) {
        Map<String, Boolean> preferences = getUserNotificationPreferences(user);
        preferences.put(notificationType, false);
        updateNotificationPreferences(user, preferences);
    }
    
    // ========== NOTIFICATION TEMPLATES ==========
    
    @Override
    public void createNotificationTemplate(String templateName, String subject, String content, String type) {
        Map<String, Object> template = new HashMap<>();
        template.put("subject", subject);
        template.put("content", content);
        template.put("type", type);
        template.put("createdAt", LocalDateTime.now());
        
        notificationTemplates.put(templateName, template);
        log.info("Created notification template: {}", templateName);
    }
    
    @Override
    public void updateNotificationTemplate(String templateName, String subject, String content) {
        Map<String, Object> template = notificationTemplates.get(templateName);
        if (template != null) {
            template.put("subject", subject);
            template.put("content", content);
            template.put("updatedAt", LocalDateTime.now());
        }
    }
    
    @Override
    public Map<String, String> getNotificationTemplate(String templateName) {
        Map<String, Object> template = notificationTemplates.get(templateName);
        if (template == null) {
            return null;
        }
        
        Map<String, String> result = new HashMap<>();
        result.put("subject", (String) template.get("subject"));
        result.put("content", (String) template.get("content"));
        return result;
    }
    
    @Override
    public void deleteNotificationTemplate(String templateName) {
        notificationTemplates.remove(templateName);
    }
    
    // ========== VALIDATION & UTILITIES ==========
    
    @Override
    public boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
    
    @Override
    public boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber != null && PHONE_PATTERN.matcher(phoneNumber).matches();
    }
    
    @Override
    public String formatNotificationMessage(String template, Map<String, Object> data) {
        if (template == null || data == null) {
            return template;
        }
        
        String result = template;
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            result = result.replace(placeholder, value);
        }
        return result;
    }
    
    @Override
    public List<String> getUserDeliveryMethods(User user) {
        List<String> methods = new ArrayList<>();
        methods.add("IN_APP");
        
        if (user.getEmail() != null) methods.add("EMAIL");
        if (user.getPhoneNumber() != null) methods.add("SMS");
        
        return methods;
    }
    
    @Override
    public boolean checkRateLimit(User user, String notificationType) {
        // Simple rate limiting - allow all for university demo
        return true;
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private Map<String, Boolean> getDefaultPreferences() {
        Map<String, Boolean> defaults = new HashMap<>();
        defaults.put("EMAIL_TRANSACTION", true);
        defaults.put("SMS_TRANSACTION", true);
        defaults.put("EMAIL_SUMMARY", true);
        defaults.put("SMS_ALERTS", true);
        defaults.put("PUSH_NOTIFICATIONS", true);
        return defaults;
    }
    
    private User getUserById(Long userId) {
        // Simplified - would normally use UserRepository
        return null;
    }
    
    // ========== STUB IMPLEMENTATIONS ==========
    
    @Override public void scheduleNotification(User user, String type, String message, LocalDate deliveryDate) { 
        log.info("Scheduled notification for user: {} on {}", user.getEmail(), deliveryDate);
    }
    
    @Override public void cancelScheduledNotification(Long notificationId) {
        log.info("Cancelled scheduled notification: {}", notificationId);
    }
    
    @Override public void processScheduledNotifications() {
        log.info("Processing scheduled notifications");
    }
    
    @Override public List<Map<String, Object>> getPendingScheduledNotifications() { return new ArrayList<>(); }
    @Override public Map<String, Object> getNotificationStatus(Long notificationId) { return new HashMap<>(); }
    @Override public void retryFailedNotifications() {}
    @Override public List<Map<String, Object>> getFailedNotifications() { return new ArrayList<>(); }
    @Override public void markNotificationAsDelivered(Long notificationId) {}
    @Override public Map<String, Object> getNotificationStatistics() { return new HashMap<>(); }
    @Override public Map<String, Object> getUserEngagementMetrics() { return new HashMap<>(); }
    @Override public Map<String, Object> getNotificationPerformanceReport(LocalDate startDate, LocalDate endDate) { return new HashMap<>(); }
    @Override public List<Map<String, Object>> getMostEffectiveNotificationTypes() { return new ArrayList<>(); }
    @Override public void configureNotificationChannel(String channelName, Map<String, String> config) {}
    @Override public boolean testNotificationChannel(String channelName) { return true; }
    @Override public List<String> getAvailableChannels() { return Arrays.asList("EMAIL", "SMS", "PUSH", "IN_APP"); }
    @Override public void toggleNotificationChannel(String channelName, boolean enabled) {}
    
    // Remaining notification methods with simple implementations
    @Override public void notifyKYCDocumentUpload(User user, String documentType) {
        createInAppNotification(user, "Document Uploaded", "Your " + documentType + " has been uploaded", "KYC");
    }
    
    @Override public void notifyKYCVerificationResult(User user, String documentType, boolean approved, String comments) {
        String status = approved ? "approved" : "rejected";
        createInAppNotification(user, "Document " + status, documentType + " " + status + ": " + comments, "KYC");
    }
    
    @Override public void notifyKYCCompletion(User user) {
        createInAppNotification(user, "KYC Complete", "Your KYC verification is complete", "KYC");
    }
    
    @Override public void notifyKYCDocumentExpiry(User user, String documentType, LocalDate expiryDate) {
        createInAppNotification(user, "Document Expiring", documentType + " expires on " + expiryDate, "KYC");
    }
    
    @Override public void notifySupportTicketCreated(User user, String ticketNumber) {
        createInAppNotification(user, "Ticket Created", "Support ticket " + ticketNumber + " created", "SUPPORT");
    }
    
    @Override public void notifySupportTicketUpdate(User user, String ticketNumber, String newStatus) {
        createInAppNotification(user, "Ticket Update", "Ticket " + ticketNumber + " status: " + newStatus, "SUPPORT");
    }
    
    @Override public void notifySupportTicketResolution(User user, String ticketNumber, String resolution) {
        createInAppNotification(user, "Ticket Resolved", "Ticket " + ticketNumber + " resolved: " + resolution, "SUPPORT");
    }
    
    @Override public void notifySupportTicketEscalation(User user, String ticketNumber) {
        createInAppNotification(user, "Ticket Escalated", "Ticket " + ticketNumber + " escalated to senior support", "SUPPORT");
    }
    
    @Override public void sendPromotionalOffer(User user, String offerTitle, String offerDetails) {
        createInAppNotification(user, offerTitle, offerDetails, "PROMOTIONAL");
    }
    
    @Override public void sendProductAnnouncement(List<User> users, String productName, String announcement) {
        for (User user : users) {
            createInAppNotification(user, "New Product: " + productName, announcement, "PROMOTIONAL");
        }
    }
    
    @Override public void sendSeasonalGreetings(List<User> users, String occasion) {
        for (User user : users) {
            createInAppNotification(user, "Seasonal Greetings", "Wishing you a happy " + occasion, "PROMOTIONAL");
        }
    }
    
    @Override public void sendNewsletter(List<User> subscribers, String content) {
        for (User user : subscribers) {
            sendEmailNotification(user.getEmail(), "Newsletter", content);
        }
    }
    
    @Override public void notifySystemMaintenance(List<User> users, LocalDate maintenanceDate, String duration) {
        for (User user : users) {
            createInAppNotification(user, "System Maintenance", 
                "Scheduled maintenance on " + maintenanceDate + " for " + duration, "SYSTEM");
        }
    }
    
    @Override public void notifySystemUpgrade(List<User> users, String upgradeDetails) {
        for (User user : users) {
            createInAppNotification(user, "System Upgrade", upgradeDetails, "SYSTEM");
        }
    }
    
    @Override public void notifyServiceOutage(List<User> users, String service, String expectedResolution) {
        for (User user : users) {
            createInAppNotification(user, "Service Outage", 
                service + " outage. Expected resolution: " + expectedResolution, "SYSTEM");
        }
    }
    
    @Override public void notifyServiceRestoration(List<User> users, String service) {
        for (User user : users) {
            createInAppNotification(user, "Service Restored", service + " has been restored", "SYSTEM");
        }
    }
    
    @Override public void sendPaymentReminders() {
        log.info("Sending payment reminders");
    }
    
    @Override public void notifyAccountInactivity(User user, int daysSinceLastActivity) {
        createInAppNotification(user, "Account Inactive", 
            "Your account has been inactive for " + daysSinceLastActivity + " days", "ACCOUNT");
    }
    
    @Override public void notifyProfileUpdateReminder(User user) {
        createInAppNotification(user, "Update Profile", "Please update your profile information", "ACCOUNT");
    }
    
    @Override public void notifyDocumentRenewalReminder(User user, String documentType, LocalDate expiryDate) {
        createInAppNotification(user, "Document Renewal", 
            documentType + " expires on " + expiryDate + ". Please renew.", "KYC");
    }
}
