package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.Loan;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class BankingEmailService {
    
    @Autowired
    private EmailService emailService;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // ========== TRANSACTION EMAILS ==========
    
    /**
     * Send transaction alert email
     */
    public boolean sendTransactionAlert(User user, Transaction transaction) {
        try {
            String subject = "Transaction Alert - " + transaction.getTransactionReference();
            
            String message = String.format(
                "Dear %s,\n\n" +
                "A transaction has been processed on your account:\n\n" +
                "═══════════════════════════════════════\n" +
                "TRANSACTION DETAILS\n" +
                "═══════════════════════════════════════\n" +
                "Amount: LKR %.2f\n" +
                "Type: %s\n" +
                "Reference: %s\n" +
                "Status: %s\n" +
                "Date: %s\n" +
                "Description: %s\n\n" +
                "If you did not authorize this transaction, please contact us immediately.\n\n" +
                "Thank you for banking with us!\n\n" +
                "Best regards,\n" +
                "ABC Online Banking Team",
                user.getFirstName(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getTransactionReference(),
                transaction.getStatus(),
                transaction.getCreatedAt().format(DATE_FORMAT),
                transaction.getDescription() != null ? transaction.getDescription() : "N/A"
            );
            
            boolean sent = emailService.sendEmail(user.getEmail(), subject, message);
            log.info("Transaction alert email sent to {}: {}", user.getEmail(), sent);
            return sent;
            
        } catch (Exception e) {
            log.error("Failed to send transaction alert email: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Send transaction receipt email
     */
    public boolean sendTransactionReceipt(User user, Transaction transaction) {
        try {
            String subject = "Transaction Receipt - " + transaction.getTransactionReference();
            
            String message = String.format(
                "Dear %s,\n\n" +
                "Here is your transaction receipt:\n\n" +
                "═══════════════════════════════════════\n" +
                "TRANSACTION RECEIPT\n" +
                "═══════════════════════════════════════\n" +
                "Reference: %s\n" +
                "Amount: LKR %.2f\n" +
                "Type: %s\n" +
                "Date: %s\n" +
                "Status: COMPLETED\n\n" +
                "Thank you for using ABC Online Banking.\n\n" +
                "Best regards,\n" +
                "ABC Banking Team",
                user.getFirstName(),
                transaction.getTransactionReference(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getCreatedAt().format(DATE_FORMAT)
            );
            
            return emailService.sendEmail(user.getEmail(), subject, message);
            
        } catch (Exception e) {
            log.error("Failed to send transaction receipt: {}", e.getMessage());
            return false;
        }
    }
    
    // ========== ACCOUNT EMAILS ==========
    
    /**
     * Send welcome email for new account
     */
    public boolean sendWelcomeEmail(User user, Account account) {
        try {
            String subject = "Welcome to ABC Online Banking!";
            
            String message = String.format(
                "Dear %s,\n\n" +
                "Welcome to ABC Online Banking! Your account has been successfully created.\n\n" +
                "═══════════════════════════════════════\n" +
                "ACCOUNT DETAILS\n" +
                "═══════════════════════════════════════\n" +
                "Account Number: %s\n" +
                "Account Type: %s\n" +
                "Account Holder: %s %s\n" +
                "Email: %s\n" +
                "Created: %s\n\n" +
                "NEXT STEPS:\n" +
                "1. Complete your KYC verification\n" +
                "2. Set up your banking preferences\n" +
                "3. Start using our services\n\n" +
                "Thank you for choosing ABC Bank!\n\n" +
                "Best regards,\n" +
                "ABC Banking Team",
                user.getFirstName(),
                account.getAccountNumber(),
                account.getAccountType(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                account.getCreatedAt().format(DATE_FORMAT)
            );
            
            boolean sent = emailService.sendEmail(user.getEmail(), subject, message);
            log.info("Welcome email sent to {}: {}", user.getEmail(), sent);
            return sent;
            
        } catch (Exception e) {
            log.error("Failed to send welcome email: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Send low balance alert
     */
    public boolean sendLowBalanceAlert(User user, Account account, BigDecimal threshold) {
        try {
            String subject = "Low Balance Alert - " + account.getAccountNumber();
            
            String message = String.format(
                "Dear %s,\n\n" +
                "Your account balance is running low.\n\n" +
                "═══════════════════════════════════════\n" +
                "ACCOUNT INFORMATION\n" +
                "═══════════════════════════════════════\n" +
                "Account Number: %s\n" +
                "Current Balance: LKR %.2f\n" +
                "Alert Threshold: LKR %.2f\n" +
                "Alert Time: %s\n\n" +
                "Please deposit funds to maintain your account balance.\n\n" +
                "You can:\n" +
                "• Transfer money from another account\n" +
                "• Visit our nearest branch\n" +
                "• Use our mobile banking app\n\n" +
                "Best regards,\n" +
                "ABC Banking Team",
                user.getFirstName(),
                account.getAccountNumber(),
                account.getBalance(),
                threshold,
                LocalDateTime.now().format(DATE_FORMAT)
            );
            
            boolean sent = emailService.sendEmail(user.getEmail(), subject, message);
            log.info("Low balance alert sent to {}: {}", user.getEmail(), sent);
            return sent;
            
        } catch (Exception e) {
            log.error("Failed to send low balance alert: {}", e.getMessage());
            return false;
        }
    }
    
    // ========== LOAN EMAILS ==========
    
    /**
     * Send loan application confirmation
     */
    public boolean sendLoanApplicationConfirmation(User user, Loan loan) {
        try {
            String subject = "Loan Application Received - " + loan.getLoanReference();
            
            String message = String.format(
                "Dear %s,\n\n" +
                "Thank you for your loan application. We have received your request.\n\n" +
                "═══════════════════════════════════════\n" +
                "LOAN APPLICATION DETAILS\n" +
                "═══════════════════════════════════════\n" +
                "Loan Reference: %s\n" +
                "Loan Type: %s\n" +
                "Requested Amount: LKR %.2f\n" +
                "Application Date: %s\n" +
                "Status: %s\n\n" +
                "NEXT STEPS:\n" +
                "1. Our team will review your application\n" +
                "2. We may contact you for additional documents\n" +
                "3. You will be notified of the decision\n\n" +
                "Processing Time: 3-5 business days\n\n" +
                "Best regards,\n" +
                "ABC Loan Department",
                user.getFirstName(),
                loan.getLoanReference(),
                loan.getLoanType(),
                loan.getRequestedAmount(),
                loan.getApplicationDate().format(DATE_FORMAT),
                loan.getStatus()
            );
            
            boolean sent = emailService.sendEmail(user.getEmail(), subject, message);
            log.info("Loan application confirmation sent to {}: {}", user.getEmail(), sent);
            return sent;
            
        } catch (Exception e) {
            log.error("Failed to send loan application confirmation: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Send loan approval notification
     */
    public boolean sendLoanApprovalNotification(User user, Loan loan) {
        try {
            String subject = "Loan Approved - " + loan.getLoanReference();
            
            String message = String.format(
                "Dear %s,\n\n" +
                "Congratulations! Your loan application has been APPROVED.\n\n" +
                "═══════════════════════════════════════\n" +
                "APPROVED LOAN DETAILS\n" +
                "═══════════════════════════════════════\n" +
                "Loan Reference: %s\n" +
                "Approved Amount: LKR %.2f\n" +
                "Interest Rate: %.2f%%\n" +
                "Loan Term: %d months\n" +
                "Monthly Payment: LKR %.2f\n" +
                "Approval Date: %s\n\n" +
                "NEXT STEPS:\n" +
                "1. Visit our branch to complete documentation\n" +
                "2. Bring required documents and ID\n" +
                "3. Funds will be disbursed after documentation\n\n" +
                "Congratulations on your loan approval!\n\n" +
                "Best regards,\n" +
                "ABC Loan Department",
                user.getFirstName(),
                loan.getLoanReference(),
                loan.getApprovedAmount(),
                loan.getInterestRate(),
                loan.getTermMonths(),
                loan.getMonthlyPayment(),
                LocalDateTime.now().format(DATE_FORMAT)
            );
            
            return emailService.sendEmail(user.getEmail(), subject, message);
            
        } catch (Exception e) {
            log.error("Failed to send loan approval notification: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Send loan rejection notification
     */
    public boolean sendLoanRejectionNotification(User user, Loan loan, String reason) {
        try {
            String subject = "Loan Application Decision - " + loan.getLoanReference();
            
            String message = String.format(
                "Dear %s,\n\n" +
                "After careful review, we regret to inform you that your loan application has been declined.\n\n" +
                "═══════════════════════════════════════\n" +
                "APPLICATION DETAILS\n" +
                "═══════════════════════════════════════\n" +
                "Loan Reference: %s\n" +
                "Requested Amount: LKR %.2f\n" +
                "Decision Date: %s\n" +
                "Reason: %s\n\n" +
                "You may reapply after addressing the mentioned concerns.\n" +
                "Our customer service team can provide guidance on improving your application.\n\n" +
                "Best regards,\n" +
                "ABC Loan Department",
                user.getFirstName(),
                loan.getLoanReference(),
                loan.getRequestedAmount(),
                LocalDateTime.now().format(DATE_FORMAT),
                reason
            );
            
            return emailService.sendEmail(user.getEmail(), subject, message);
            
        } catch (Exception e) {
            log.error("Failed to send loan rejection notification: {}", e.getMessage());
            return false;
        }
    }
    
    // ========== SECURITY EMAILS ==========
    
    /**
     * Send password change confirmation
     */
    public boolean sendPasswordChangeConfirmation(User user) {
        try {
            String subject = "Password Changed Successfully";
            
            String message = String.format(
                "Dear %s,\n\n" +
                "Your account password has been changed successfully.\n\n" +
                "═══════════════════════════════════════\n" +
                "SECURITY ALERT\n" +
                "═══════════════════════════════════════\n" +
                "Account: %s\n" +
                "Password Changed: %s\n\n" +
                "If you did not make this change, please contact us immediately.\n\n" +
                "SECURITY TIPS:\n" +
                "• Use a strong, unique password\n" +
                "• Never share your login credentials\n" +
                "• Log out completely after banking\n\n" +
                "Best regards,\n" +
                "ABC Security Team",
                user.getFirstName(),
                user.getEmail(),
                LocalDateTime.now().format(DATE_FORMAT)
            );
            
            boolean sent = emailService.sendEmail(user.getEmail(), subject, message);
            log.info("Password change confirmation sent to {}: {}", user.getEmail(), sent);
            return sent;
            
        } catch (Exception e) {
            log.error("Failed to send password change confirmation: {}", e.getMessage());
            return false;
        }
    }
    
    // ========== KYC EMAILS ==========
    
    /**
     * Send KYC document upload confirmation
     */
    public boolean sendKYCDocumentConfirmation(User user, String documentType) {
        try {
            String subject = "KYC Document Received - " + documentType;
            
            String message = String.format(
                "Dear %s,\n\n" +
                "We have received your KYC document for verification.\n\n" +
                "═══════════════════════════════════════\n" +
                "DOCUMENT DETAILS\n" +
                "═══════════════════════════════════════\n" +
                "Document Type: %s\n" +
                "Submitted On: %s\n" +
                "Status: Under Review\n\n" +
                "VERIFICATION PROCESS:\n" +
                "• Our team will verify your document\n" +
                "• Processing time: 1-2 business days\n" +
                "• You will be notified of the result\n\n" +
                "Thank you for your cooperation!\n\n" +
                "Best regards,\n" +
                "ABC KYC Team",
                user.getFirstName(),
                documentType,
                LocalDateTime.now().format(DATE_FORMAT)
            );
            
            boolean sent = emailService.sendEmail(user.getEmail(), subject, message);
            log.info("KYC document confirmation sent to {}: {}", user.getEmail(), sent);
            return sent;
            
        } catch (Exception e) {
            log.error("Failed to send KYC document confirmation: {}", e.getMessage());
            return false;
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Send test email
     */
    public boolean sendTestEmail(String toEmail) {
        try {
            String subject = "ABC Banking - Email Service Test";
            String message = String.format(
                "This is a test email from ABC Online Banking System.\n\n" +
                "Email service is working correctly!\n\n" +
                "Test sent: %s\n\n" +
                "Best regards,\n" +
                "ABC Banking System",
                LocalDateTime.now().format(DATE_FORMAT)
            );
            
            boolean sent = emailService.sendEmail(toEmail, subject, message);
            log.info("Test email sent to {}: {}", toEmail, sent);
            return sent;
            
        } catch (Exception e) {
            log.error("Failed to send test email: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get email service status for banking operations
     */
    public Map<String, Object> getEmailServiceStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("emailServiceWorking", emailService.isEmailServiceWorking());
        status.put("configInfo", emailService.getEmailServiceStatus());
        status.put("checkTime", LocalDateTime.now().format(DATE_FORMAT));
        return status;
    }
}