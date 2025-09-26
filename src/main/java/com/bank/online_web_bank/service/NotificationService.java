package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Loan;
import com.bank.online_web_bank.entity.Account;

import java.math.BigDecimal;

public interface NotificationService {
    
    // ========== CORE EMAIL NOTIFICATIONS ==========
    
    /**
     * Send basic email notification
     */
    boolean sendEmail(String toEmail, String subject, String message);
    
    /**
     * Send test email
     */
    boolean sendTestEmail(String toEmail);
    
    // ========== TRANSACTION NOTIFICATIONS ==========
    
    /**
     * Send transaction completion notification
     */
    void notifyTransactionCompleted(User user, Transaction transaction);
    
    /**
     * Send failed transaction notification
     */
    void notifyTransactionFailed(User user, String transactionReference, String reason);
    
    // ========== ACCOUNT NOTIFICATIONS ==========
    
    /**
     * Send welcome email for new account
     */
    void notifyAccountCreated(User user, Account account);
    
    /**
     * Send low balance alert
     */
    void notifyLowBalance(User user, Account account, BigDecimal threshold);
    
    // ========== LOAN NOTIFICATIONS ==========
    
    /**
     * Send loan application confirmation
     */
    void notifyLoanApplicationSubmitted(User user, Loan loan);
    
    /**
     * Send loan approval/rejection notification
     */
    void notifyLoanStatusUpdate(User user, Loan loan, String newStatus);
    
    // ========== SECURITY NOTIFICATIONS ==========
    
    /**
     * Send password change notification
     */
    void notifyPasswordChange(User user);
    
    /**
     * Send login attempt notification
     */
    void notifyLoginAttempt(User user, boolean successful);
    
    // ========== KYC NOTIFICATIONS ==========
    
    /**
     * Send KYC document upload confirmation
     */
    void notifyKYCDocumentUpload(User user, String documentType);
    
    /**
     * Send KYC verification result
     */
    void notifyKYCVerificationResult(User user, String documentType, boolean approved);
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Check if email service is working
     */
    boolean isEmailServiceWorking();
    
    /**
     * Get email service status
     */
    String getEmailServiceStatus();

    void notifySupportTicketCreated(User customer, String ticketNumber);

    void notifySupportTicketResolution(User customer, String ticketNumber, String resolution);

    void notifySupportTicketUpdate(User customer, String ticketNumber, String displayName);

    void notifySupportTicketEscalation(User customer, String ticketNumber);
}