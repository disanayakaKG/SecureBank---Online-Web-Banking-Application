package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Loan;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.service.NotificationService;
import com.bank.online_web_bank.service.EmailService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {
    
    @Autowired
    private EmailService emailService;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // ========== CORE EMAIL NOTIFICATIONS ==========
    
    @Override
    public boolean sendEmail(String toEmail, String subject, String message) {
        try {
            log.info("Sending email to: {} - Subject: {}", toEmail, subject);
            return emailService.sendEmail(toEmail, subject, message);
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean sendTestEmail(String toEmail) {
        try {
            log.info("Sending test email to: {}", toEmail);
            return emailService.sendTestEmail(toEmail);
        } catch (Exception e) {
            log.error("Failed to send test email: {}", e.getMessage());
            return false;
        }
    }
    
    // ========== TRANSACTION NOTIFICATIONS ==========
    
    @Override
    public void notifyTransactionCompleted(User user, Transaction transaction) {
        try {
            log.info("Sending transaction completion notification to: {}", user.getEmail());
            
            emailService.sendTransactionAlert(
                user.getEmail(),
                user.getFirstName(),
                transaction.getAmount().toString(),
                transaction.getTransactionType().toString(),
                transaction.getTransactionReference()
            );
            
        } catch (Exception e) {
            log.error("Failed to send transaction completion notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyTransactionFailed(User user, String transactionReference, String reason) {
        try {
            String subject = "Transaction Failed - " + transactionReference;
            String message = String.format(
                "Dear %s,\n\n" +
                "Your transaction has failed:\n\n" +
                "Reference: %s\n" +
                "Reason: %s\n" +
                "Time: %s\n\n" +
                "Please try again or contact support.\n\n" +
                "Best regards,\n" +
                "Sri Lanka Bank Team",
                user.getFirstName(),
                transactionReference,
                reason,
                LocalDateTime.now().format(DATE_FORMAT)
            );
            
            sendEmail(user.getEmail(), subject, message);
            log.info("Transaction failure notification sent to: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("Failed to send transaction failure notification: {}", e.getMessage());
        }
    }
    
    // ========== ACCOUNT NOTIFICATIONS ==========
    
    @Override
    public void notifyAccountCreated(User user, Account account) {
        try {
            log.info("Sending account creation notification to: {}", user.getEmail());
            
            emailService.sendWelcomeEmail(
                user.getEmail(),
                user.getFirstName(),
                account.getAccountNumber()
            );
            
        } catch (Exception e) {
            log.error("Failed to send account creation notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyLowBalance(User user, Account account, BigDecimal threshold) {
        try {
            log.info("Sending low balance alert to: {}", user.getEmail());
            
            emailService.sendLowBalanceAlert(
                user.getEmail(),
                user.getFirstName(),
                account.getAccountNumber(),
                account.getBalance().toString()
            );
            
        } catch (Exception e) {
            log.error("Failed to send low balance alert: {}", e.getMessage());
        }
    }
    
    // ========== LOAN NOTIFICATIONS ==========
    
    @Override
    public void notifyLoanApplicationSubmitted(User user, Loan loan) {
        try {
            log.info("Sending loan application confirmation to: {}", user.getEmail());
            
            emailService.sendLoanNotification(
                user.getEmail(),
                user.getFirstName(),
                loan.getLoanReference(),
                "APPLICATION_SUBMITTED",
                loan.getRequestedAmount().toString()
            );
            
        } catch (Exception e) {
            log.error("Failed to send loan application notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyLoanStatusUpdate(User user, Loan loan, String newStatus) {
        try {
            log.info("Sending loan status update to: {}", user.getEmail());
            
            String amount = loan.getApprovedAmount() != null ? 
                           loan.getApprovedAmount().toString() : 
                           loan.getRequestedAmount().toString();
            
            emailService.sendLoanNotification(
                user.getEmail(),
                user.getFirstName(),
                loan.getLoanReference(),
                newStatus,
                amount
            );
            
        } catch (Exception e) {
            log.error("Failed to send loan status update: {}", e.getMessage());
        }
    }
    
    // ========== SECURITY NOTIFICATIONS ==========
    
    @Override
    public void notifyPasswordChange(User user) {
        try {
            log.info("Sending password change notification to: {}", user.getEmail());
            
            emailService.sendPasswordChangeNotification(
                user.getEmail(),
                user.getFirstName()
            );
            
        } catch (Exception e) {
            log.error("Failed to send password change notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyLoginAttempt(User user, boolean successful) {
        try {
            String status = successful ? "SUCCESSFUL" : "FAILED";
            String subject = status + " Login Attempt";
            String message = String.format(
                "Dear %s,\n\n" +
                "A login attempt was made on your account:\n\n" +
                "Status: %s\n" +
                "Time: %s\n\n" +
                "If this wasn't you, please contact support immediately.\n\n" +
                "Best regards,\n" +
                "Sri Lanka Bank Security Team",
                user.getFirstName(),
                status,
                LocalDateTime.now().format(DATE_FORMAT)
            );
            
            sendEmail(user.getEmail(), subject, message);
            log.info("Login attempt notification sent to: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("Failed to send login attempt notification: {}", e.getMessage());
        }
    }
    
    // ========== KYC NOTIFICATIONS ==========
    
    @Override
    public void notifyKYCDocumentUpload(User user, String documentType) {
        try {
            String subject = "KYC Document Received - " + documentType;
            String message = String.format(
                "Dear %s,\n\n" +
                "We have received your KYC document:\n\n" +
                "Document Type: %s\n" +
                "Uploaded: %s\n" +
                "Status: Under Review\n\n" +
                "We will notify you once verification is complete.\n\n" +
                "Best regards,\n" +
                "Sri Lanka Bank KYC Team",
                user.getFirstName(),
                documentType,
                LocalDateTime.now().format(DATE_FORMAT)
            );
            
            sendEmail(user.getEmail(), subject, message);
            log.info("KYC document upload notification sent to: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("Failed to send KYC document upload notification: {}", e.getMessage());
        }
    }
    
    @Override
    public void notifyKYCVerificationResult(User user, String documentType, boolean approved) {
        try {
            String status = approved ? "APPROVED" : "REJECTED";
            String subject = "KYC Document " + status + " - " + documentType;
            String message = String.format(
                "Dear %s,\n\n" +
                "Your KYC document verification is complete:\n\n" +
                "Document Type: %s\n" +
                "Status: %s\n" +
                "Verified: %s\n\n" +
                "%s\n\n" +
                "Best regards,\n" +
                "Sri Lanka Bank KYC Team",
                user.getFirstName(),
                documentType,
                status,
                LocalDateTime.now().format(DATE_FORMAT),
                approved ? "Thank you for completing your verification." : "Please resubmit with correct information."
            );
            
            sendEmail(user.getEmail(), subject, message);
            log.info("KYC verification result sent to: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("Failed to send KYC verification result: {}", e.getMessage());
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    @Override
    public boolean isEmailServiceWorking() {
        try {
            return emailService.isEmailServiceWorking();
        } catch (Exception e) {
            log.error("Error checking email service: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public String getEmailServiceStatus() {
        try {
            return emailService.getEmailServiceStatus();
        } catch (Exception e) {
            log.error("Error getting email service status: {}", e.getMessage());
            return "Email service status unavailable";
        }
    }

    @Override
    public void notifySupportTicketCreated(User customer, String ticketNumber) {
        String subject = "Support Ticket Created - " + ticketNumber;
        String message = String.format(
            "Dear %s,\n\n" +
            "Your support ticket has been created successfully:\n\n" +
            "Ticket Number: %s\n" +
            "Status: Open\n\n" +
            "Our support team will get back to you shortly.\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank Support Team",
            customer.getFirstName(),
            ticketNumber
        );

        sendEmail(customer.getEmail(), subject, message);
        log.info("Support ticket created notification sent to: {}", customer.getEmail());
    }

    @Override
    public void notifySupportTicketResolution(User customer, String ticketNumber, String resolution) {
        String subject = "Support Ticket Resolved - " + ticketNumber;
        String message = String.format(
            "Dear %s,\n\n" +
            "Your support ticket has been resolved:\n\n" +
            "Ticket Number: %s\n" +
            "Resolution: %s\n\n" +
            "Thank you for your patience.\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank Support Team",
            customer.getFirstName(),
            ticketNumber,
            resolution
        );

        sendEmail(customer.getEmail(), subject, message);
        log.info("Support ticket resolution notification sent to: {}", customer.getEmail());
    }

    @Override
    public void notifySupportTicketUpdate(User customer, String ticketNumber, String displayName) {
        String subject = "Support Ticket Update - " + ticketNumber;
        String message = String.format(
            "Dear %s,\n\n" +
            "There is an update on your support ticket:\n\n" +
            "Ticket Number: %s\n" +
            "Updated By: %s\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank Support Team",
            customer.getFirstName(),
            ticketNumber,
            displayName
        );

        sendEmail(customer.getEmail(), subject, message);
        log.info("Support ticket update notification sent to: {}", customer.getEmail());
    }

    @Override
    public void notifySupportTicketEscalation(User customer, String ticketNumber) {
        String subject = "Support Ticket Escalated - " + ticketNumber;
        String message = String.format(
            "Dear %s,\n\n" +
            "Your support ticket has been escalated:\n\n" +
            "Ticket Number: %s\n\n" +
            "Our senior support team will review it shortly.\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank Support Team",
            customer.getFirstName(),
            ticketNumber
        );

        sendEmail(customer.getEmail(), subject, message);
        log.info("Support ticket escalation notification sent to: {}", customer.getEmail());
    }
}