package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Loan;
import com.bank.online_web_bank.entity.Account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * NotificationService - University Level Interface
 * Comprehensive notification management system for banking operations
 * Handles email, SMS, push notifications, and in-app messaging
 */
public interface NotificationService {
    
    // ========== EMAIL NOTIFICATIONS ==========
    
    /**
     * Send email notification
     */
    boolean sendEmailNotification(String toEmail, String subject, String message);
    
    /**
     * Send email with template
     */
    boolean sendEmailWithTemplate(String toEmail, String templateName, Map<String, Object> templateData);
    
    /**
     * Send bulk email notifications
     */
    void sendBulkEmailNotifications(List<String> recipients, String subject, String message);
    
    /**
     * Send email with attachments
     */
    boolean sendEmailWithAttachment(String toEmail, String subject, String message, 
                                   List<String> attachmentPaths);
    
    // ========== SMS NOTIFICATIONS ==========
    
    /**
     * Send SMS notification
     */
    boolean sendSMSNotification(String phoneNumber, String message);
    
    /**
     * Send SMS with template
     */
    boolean sendSMSWithTemplate(String phoneNumber, String templateName, Map<String, Object> templateData);
    
    /**
     * Send bulk SMS notifications
     */
    void sendBulkSMSNotifications(List<String> phoneNumbers, String message);
    
    /**
     * Send OTP via SMS
     */
    boolean sendOTPSMS(String phoneNumber, String otp);
    
    // ========== PUSH NOTIFICATIONS ==========
    
    /**
     * Send push notification to user
     */
    boolean sendPushNotification(User user, String title, String message);
    
    /**
     * Send push notification to multiple users
     */
    void sendBulkPushNotifications(List<User> users, String title, String message);
    
    /**
     * Send push notification with data
     */
    boolean sendPushNotificationWithData(User user, String title, String message, Map<String, Object> data);
    
    // ========== IN-APP NOTIFICATIONS ==========
    
    /**
     * Create in-app notification
     */
    void createInAppNotification(User user, String title, String message, String type);
    
    /**
     * Mark in-app notification as read
     */
    void markNotificationAsRead(Long notificationId, User user);
    
    /**
     * Get user's unread notifications
     */
    List<Map<String, Object>> getUnreadNotifications(User user);
    
    /**
     * Get user's notification history
     */
    List<Map<String, Object>> getNotificationHistory(User user, int limit);
    
    // ========== TRANSACTION NOTIFICATIONS ==========
    
    /**
     * Send transaction success notification
     */
    void notifyTransactionSuccess(Transaction transaction);
    
    /**
     * Send transaction failure notification
     */
    void notifyTransactionFailure(User user, String transactionType, BigDecimal amount, String reason);
    
    /**
     * Send low balance alert
     */
    void notifyLowBalance(Account account);
    
    /**
     * Send high value transaction alert
     */
    void notifyHighValueTransaction(Transaction transaction);
    
    /**
     * Send daily transaction summary
     */
    void sendDailyTransactionSummary(User user);
    
    // ========== ACCOUNT NOTIFICATIONS ==========
    
    /**
     * Send account creation confirmation
     */
    void notifyAccountCreation(Account account);
    
    /**
     * Send account status change notification
     */
    void notifyAccountStatusChange(Account account, String oldStatus, String newStatus);
    
    /**
     * Send account closure notification
     */
    void notifyAccountClosure(Account account, String reason);
    
    /**
     * Send account activation notification
     */
    void notifyAccountActivation(Account account);
    
    /**
     * Send account maintenance notification
     */
    void notifyAccountMaintenance(Account account, String maintenanceType, LocalDate scheduledDate);
    
    // ========== LOAN NOTIFICATIONS ==========
    
    /**
     * Send loan application confirmation
     */
    void notifyLoanApplication(Loan loan);
    
    /**
     * Send loan approval notification
     */
    void notifyLoanApproval(Loan loan);
    
    /**
     * Send loan rejection notification
     */
    void notifyLoanRejection(Loan loan, String reason);
    
    /**
     * Send loan disbursement notification
     */
    void notifyLoanDisbursement(Loan loan);
    
    /**
     * Send EMI due reminder
     */
    void notifyEMIDue(Loan loan, LocalDate dueDate);
    
    /**
     * Send EMI overdue alert
     */
    void notifyEMIOverdue(Loan loan, int daysPastDue);
    
    /**
     * Send EMI payment confirmation
     */
    void notifyEMIPayment(Loan loan, BigDecimal paidAmount);
    
    /**
     * Send loan closure notification
     */
    void notifyLoanClosure(Loan loan);
    
    // ========== SECURITY NOTIFICATIONS ==========
    
    /**
     * Send login alert
     */
    void notifyLogin(User user, String deviceInfo, String ipAddress);
    
    /**
     * Send suspicious activity alert
     */
    void notifySuspiciousActivity(User user, String activityType, String details);
    
    /**
     * Send password change notification
     */
    void notifyPasswordChange(User user);
    
    /**
     * Send account lockout notification
     */
    void notifyAccountLockout(User user, String reason);
    
    /**
     * Send security breach alert
     */
    void notifySecurityBreach(User user, String breachType);
    
    /**
     * Send device registration notification
     */
    void notifyDeviceRegistration(User user, String deviceInfo);
    
    // ========== KYC NOTIFICATIONS ==========
    
    /**
     * Send KYC document upload confirmation
     */
    void notifyKYCDocumentUpload(User user, String documentType);
    
    /**
     * Send KYC document verification result
     */
    void notifyKYCVerificationResult(User user, String documentType, boolean approved, String comments);
    
    /**
     * Send KYC completion notification
     */
    void notifyKYCCompletion(User user);
    
    /**
     * Send KYC document expiry reminder
     */
    void notifyKYCDocumentExpiry(User user, String documentType, LocalDate expiryDate);
    
    // ========== SUPPORT NOTIFICATIONS ==========
    
    /**
     * Send support ticket creation confirmation
     */
    void notifySupportTicketCreated(User user, String ticketNumber);
    
    /**
     * Send support ticket status update
     */
    void notifySupportTicketUpdate(User user, String ticketNumber, String newStatus);
    
    /**
     * Send support ticket resolution
     */
    void notifySupportTicketResolution(User user, String ticketNumber, String resolution);
    
    /**
     * Send support ticket escalation
     */
    void notifySupportTicketEscalation(User user, String ticketNumber);
    
    // ========== PROMOTIONAL NOTIFICATIONS ==========
    
    /**
     * Send promotional offers
     */
    void sendPromotionalOffer(User user, String offerTitle, String offerDetails);
    
    /**
     * Send product announcements
     */
    void sendProductAnnouncement(List<User> users, String productName, String announcement);
    
    /**
     * Send seasonal greetings
     */
    void sendSeasonalGreetings(List<User> users, String occasion);
    
    /**
     * Send newsletter
     */
    void sendNewsletter(List<User> subscribers, String content);
    
    // ========== SYSTEM NOTIFICATIONS ==========
    
    /**
     * Send system maintenance notification
     */
    void notifySystemMaintenance(List<User> users, LocalDate maintenanceDate, String duration);
    
    /**
     * Send system upgrade notification
     */
    void notifySystemUpgrade(List<User> users, String upgradeDetails);
    
    /**
     * Send service outage notification
     */
    void notifyServiceOutage(List<User> users, String service, String expectedResolution);
    
    /**
     * Send service restoration notification
     */
    void notifyServiceRestoration(List<User> users, String service);
    
    // ========== REMINDER NOTIFICATIONS ==========
    
    /**
     * Send payment due reminders
     */
    void sendPaymentReminders();
    
    /**
     * Send account inactivity reminder
     */
    void notifyAccountInactivity(User user, int daysSinceLastActivity);
    
    /**
     * Send profile update reminder
     */
    void notifyProfileUpdateReminder(User user);
    
    /**
     * Send document renewal reminder
     */
    void notifyDocumentRenewalReminder(User user, String documentType, LocalDate expiryDate);
    
    // ========== NOTIFICATION PREFERENCES ==========
    
    /**
     * Update user notification preferences
     */
    void updateNotificationPreferences(User user, Map<String, Boolean> preferences);
    
    /**
     * Get user notification preferences
     */
    Map<String, Boolean> getUserNotificationPreferences(User user);
    
    /**
     * Check if user has notification enabled
     */
    boolean isNotificationEnabled(User user, String notificationType);
    
    /**
     * Unsubscribe user from notifications
     */
    void unsubscribeUser(User user, String notificationType);
    
    // ========== NOTIFICATION TEMPLATES ==========
    
    /**
     * Create notification template
     */
    void createNotificationTemplate(String templateName, String subject, String content, String type);
    
    /**
     * Update notification template
     */
    void updateNotificationTemplate(String templateName, String subject, String content);
    
    /**
     * Get notification template
     */
    Map<String, String> getNotificationTemplate(String templateName);
    
    /**
     * Delete notification template
     */
    void deleteNotificationTemplate(String templateName);
    
    // ========== NOTIFICATION SCHEDULING ==========
    
    /**
     * Schedule notification for future delivery
     */
    void scheduleNotification(User user, String type, String message, LocalDate deliveryDate);
    
    /**
     * Cancel scheduled notification
     */
    void cancelScheduledNotification(Long notificationId);
    
    /**
     * Process scheduled notifications
     */
    void processScheduledNotifications();
    
    /**
     * Get pending scheduled notifications
     */
    List<Map<String, Object>> getPendingScheduledNotifications();
    
    // ========== NOTIFICATION DELIVERY STATUS ==========
    
    /**
     * Get notification delivery status
     */
    Map<String, Object> getNotificationStatus(Long notificationId);
    
    /**
     * Retry failed notifications
     */
    void retryFailedNotifications();
    
    /**
     * Get failed notifications
     */
    List<Map<String, Object>> getFailedNotifications();
    
    /**
     * Mark notification as delivered
     */
    void markNotificationAsDelivered(Long notificationId);
    
    // ========== NOTIFICATION ANALYTICS ==========
    
    /**
     * Get notification delivery statistics
     */
    Map<String, Object> getNotificationStatistics();
    
    /**
     * Get user engagement metrics
     */
    Map<String, Object> getUserEngagementMetrics();
    
    /**
     * Get notification performance report
     */
    Map<String, Object> getNotificationPerformanceReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get most effective notification types
     */
    List<Map<String, Object>> getMostEffectiveNotificationTypes();
    
    // ========== NOTIFICATION CHANNELS ==========
    
    /**
     * Configure notification channels
     */
    void configureNotificationChannel(String channelName, Map<String, String> config);
    
    /**
     * Test notification channel
     */
    boolean testNotificationChannel(String channelName);
    
    /**
     * Get available notification channels
     */
    List<String> getAvailableChannels();
    
    /**
     * Enable/disable notification channel
     */
    void toggleNotificationChannel(String channelName, boolean enabled);
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate email format
     */
    boolean isValidEmail(String email);
    
    /**
     * Validate phone number format
     */
    boolean isValidPhoneNumber(String phoneNumber);
    
    /**
     * Format notification message
     */
    String formatNotificationMessage(String template, Map<String, Object> data);
    
    /**
     * Get notification delivery methods for user
     */
    List<String> getUserDeliveryMethods(User user);
    
    /**
     * Check notification rate limits
     */
    boolean checkRateLimit(User user, String notificationType);
}