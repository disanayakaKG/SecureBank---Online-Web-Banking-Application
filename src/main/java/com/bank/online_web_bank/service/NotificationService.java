package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Loan;
import com.bank.online_web_bank.entity.Account;

import java.math.BigDecimal;

public interface NotificationService {
    
    // ========== CORE EMAIL NOTIFICATIONS ==========
    
    boolean sendEmail(String toEmail, String subject, String message);
    
    boolean sendTestEmail(String toEmail);
    
    // ========== TRANSACTION NOTIFICATIONS ==========

    void notifyTransactionCompleted(User user, Transaction transaction);

    void notifyTransactionFailed(User user, String transactionReference, String reason);
    
    // ========== ACCOUNT NOTIFICATIONS ==========

    void notifyAccountCreated(User user, Account account);

    void notifyLowBalance(User user, Account account, BigDecimal threshold);
    
    // ========== LOAN NOTIFICATIONS ==========

    void notifyLoanApplicationSubmitted(User user, Loan loan);

    void notifyLoanStatusUpdate(User user, Loan loan, String newStatus);
    
    // ========== SECURITY NOTIFICATIONS ==========

    void notifyPasswordChange(User user);

    void notifyLoginAttempt(User user, boolean successful);
    
    // ========== KYC NOTIFICATIONS ==========
 
    void notifyKYCDocumentUpload(User user, String documentType);

    void notifyKYCVerificationResult(User user, String documentType, boolean approved);
    
    // ========== UTILITY METHODS ==========

    boolean isEmailServiceWorking();

    String getEmailServiceStatus();

    void notifySupportTicketCreated(User customer, String ticketNumber);

    void notifySupportTicketResolution(User customer, String ticketNumber, String resolution);

    void notifySupportTicketUpdate(User customer, String ticketNumber, String displayName);

    void notifySupportTicketEscalation(User customer, String ticketNumber);
}