package com.bank.online_web_bank.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${app.mail.from:noreply@abcbank.com}")
    private String fromEmail;
    
    @Value("${app.mail.enabled:true}")
    private boolean emailEnabled;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Send simple email
     */
    public boolean sendEmail(String toEmail, String subject, String message) {
        try {
            if (!emailEnabled) {
                log.info("Email disabled - Would send to: {} Subject: {}", toEmail, subject);
                return true;
            }
            
            if (!isValidEmail(toEmail)) {
                log.error("Invalid email address: {}", toEmail);
                return false;
            }
            
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(fromEmail);
            mailMessage.setTo(toEmail);
            mailMessage.setSubject(subject);
            mailMessage.setText(message);
            
            mailSender.send(mailMessage);
            log.info("Email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            return false;
        }
    }
    
    /**
     * Send transaction alert email
     */
    public boolean sendTransactionAlert(String toEmail, String customerName, 
                                      String amount, String type, String reference) {
        String subject = "Transaction Alert - " + reference;
        String message = String.format(
            "Dear %s,\n\n" +
            "A transaction has been processed on your account:\n\n" +
            "Amount: LKR %s\n" +
            "Type: %s\n" +
            "Reference: %s\n" +
            "Date: %s\n\n" +
            "If you did not authorize this transaction, please contact us immediately.\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank Team",
            customerName, amount, type, reference, LocalDateTime.now().format(DATE_FORMAT)
        );
        
        return sendEmail(toEmail, subject, message);
    }
    
    /**
     * Send welcome email
     */
    public boolean sendWelcomeEmail(String toEmail, String customerName, String accountNumber) {
        String subject = "Welcome to Sri Lanka Online Banking!";
        String message = String.format(
            "Dear %s,\n\n" +
            "Welcome to Sri Lanka Online Banking!\n\n" +
            "Your account has been successfully created:\n" +
            "Account Number: %s\n" +
            "Created: %s\n\n" +
            "You can now access all our banking services.\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank Team",
            customerName, accountNumber, LocalDateTime.now().format(DATE_FORMAT)
        );
        
        return sendEmail(toEmail, subject, message);
    }
    
    /**
     * Send low balance alert
     */
    public boolean sendLowBalanceAlert(String toEmail, String customerName, 
                                     String accountNumber, String currentBalance) {
        String subject = "Low Balance Alert - " + accountNumber;
        String message = String.format(
            "Dear %s,\n\n" +
            "Your account balance is running low:\n\n" +
            "Account: %s\n" +
            "Current Balance: LKR %s\n" +
            "Date: %s\n\n" +
            "Please deposit funds to maintain your account.\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank Team",
            customerName, accountNumber, currentBalance, LocalDateTime.now().format(DATE_FORMAT)
        );
        
        return sendEmail(toEmail, subject, message);
    }
    
    /**
     * Send loan notification
     */
    public boolean sendLoanNotification(String toEmail, String customerName, 
                                      String loanReference, String status, String amount) {
        String subject = "Loan Update - " + loanReference;
        String message = String.format(
            "Dear %s,\n\n" +
            "Your loan application has been updated:\n\n" +
            "Loan Reference: %s\n" +
            "Status: %s\n" +
            "Amount: LKR %s\n" +
            "Date: %s\n\n" +
            "Thank you for choosing Sri Lanka Bank.\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank Loan Department",
            customerName, loanReference, status, amount, LocalDateTime.now().format(DATE_FORMAT)
        );
        
        return sendEmail(toEmail, subject, message);
    }
    
    /**
     * Send password change notification
     */
    public boolean sendPasswordChangeNotification(String toEmail, String customerName) {
        String subject = "Password Changed Successfully";
        String message = String.format(
            "Dear %s,\n\n" +
            "Your account password has been changed successfully.\n\n" +
            "Changed: %s\n\n" +
            "If you did not make this change, please contact us immediately.\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank Security Team",
            customerName, LocalDateTime.now().format(DATE_FORMAT)
        );
        
        return sendEmail(toEmail, subject, message);
    }
    
    /**
     * Send test email
     */
    public boolean sendTestEmail(String toEmail) {
        String subject = "Sri Lanka Banking - Email Test";
        String message = String.format(
            "This is a test email from Sri Lanka Online Banking System.\n\n" +
            "Email service is working correctly!\n\n" +
            "Test sent: %s\n\n" +
            "Best regards,\n" +
            "Sri Lanka Bank System",
            LocalDateTime.now().format(DATE_FORMAT)
        );
        
        return sendEmail(toEmail, subject, message);
    }
    
    /**
     * Validate email address
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    }
    
    /**
     * Check if email service is working
     */
    public boolean isEmailServiceWorking() {
        try {
            if (!emailEnabled) {
                return false;
            }
            mailSender.createMimeMessage();
            return true;
        } catch (Exception e) {
            log.error("Email service not working: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get email service status
     */
    public String getEmailServiceStatus() {
        return String.format(
            "Email Service: %s | From: %s | Time: %s",
            emailEnabled ? "ENABLED" : "DISABLED",
            fromEmail,
            LocalDateTime.now().format(DATE_FORMAT)
        );
    }
}