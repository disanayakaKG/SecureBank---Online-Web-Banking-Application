package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.LoginOtp;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.repository.LoginOtpRepository;
import com.bank.online_web_bank.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.internet.MimeMessage;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
public class OtpService {

    @Autowired
    private LoginOtpRepository loginOtpRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.mail.from-name:Sri Lanka Bank System}")
    private String fromName;

    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final SecureRandom random = new SecureRandom();

    /**
     * Generate and send OTP for customer login
     */
    @Transactional
    public String generateAndSendOtp(String email, String ipAddress, String userAgent) {
        // Check if user exists and is a customer
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        User user = userOpt.get();
        
        // Only customers need OTP
        if (user.getRole() != UserRole.CUSTOMER) {
            throw new RuntimeException("OTP is only required for customer login");
        }

        // Invalidate old OTPs
        loginOtpRepository.invalidateOldOtps(email);

        // Generate new OTP
        String otpCode = generateOtpCode();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES);

        LoginOtp loginOtp = LoginOtp.builder()
                .email(email)
                .otpCode(otpCode)
                .expiresAt(expiresAt)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .isUsed(false)
                .attempts(0)
                .build();

        loginOtpRepository.save(loginOtp);

        // Send OTP email
        sendOtpEmail(email, user.getFirstName(), otpCode);

        log.info("OTP generated and sent to: {}", email);
        return otpCode;
    }

    /**
     * Verify OTP code
     */
    @Transactional
    public boolean verifyOtp(String email, String otpCode) {
        Optional<LoginOtp> otpOpt = loginOtpRepository.findByEmailAndOtpCodeAndIsUsedFalse(email, otpCode);

        if (otpOpt.isEmpty()) {
            log.warn("Invalid OTP attempt for email: {}", email);
            return false;
        }

        LoginOtp loginOtp = otpOpt.get();

        // Increment attempts
        loginOtp.setAttempts(loginOtp.getAttempts() + 1);
        loginOtpRepository.save(loginOtp);

        // Check if OTP is valid
        if (!loginOtp.isValid()) {
            log.warn("OTP invalid for email: {} - Expired: {}, Used: {}, Attempts: {}", 
                    email, loginOtp.isExpired(), loginOtp.getIsUsed(), loginOtp.getAttempts());
            return false;
        }

        // Mark as used
        loginOtp.setIsUsed(true);
        loginOtp.setUsedAt(LocalDateTime.now());
        loginOtpRepository.save(loginOtp);

        log.info("OTP verified successfully for: {}", email);
        return true;
    }

    /**
     * Check if user needs OTP (only customers)
     */
    public boolean needsOtp(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return false;
        }
        return userOpt.get().getRole() == UserRole.CUSTOMER;
    }

    /**
     * Generate random 6-digit OTP
     */
    private String generateOtpCode() {
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    /**
     * Send OTP email with attractive HTML template
     */
    private void sendOtpEmail(String toEmail, String firstName, String otpCode) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(toEmail);
            helper.setSubject("🔐 Your Login Verification Code - Sri Lanka Bank");

            String htmlContent = buildOtpEmailHtml(firstName, otpCode);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("OTP email sent successfully to: {}", toEmail);

        } catch (Exception e) {
            log.error("Failed to send OTP email to {}: {}", toEmail, e.getMessage());
            log.warn("=== DEMO MODE === Failed to send OTP email. Displaying OTP in console instead!");
            log.warn("=== DEMO MODE === OTP CODE FOR {}: {}", toEmail, otpCode);
            System.out.println("==================================================");
            System.out.println(">>> DEMO MODE: OTP CODE FOR " + toEmail + " IS: " + otpCode + " <<<");
            System.out.println("==================================================");
        }
    }

    /**
     * Build attractive HTML email template for OTP
     */
    private String buildOtpEmailHtml(String firstName, String otpCode) {
        // Using String.format with proper escaping for # symbols
        String template = "<!DOCTYPE html>" +
            "<html>" +
            "<head>" +
            "<meta charset=\"UTF-8\">" +
            "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
            "<style>" +
            "* { margin: 0; padding: 0; box-sizing: border-box; }" +
            "body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(135deg, rgb(102,126,234) 0%%, rgb(118,75,162) 100%%); padding: 20px; }" +
            ".container { max-width: 600px; margin: 0 auto; background: rgb(255,255,255); border-radius: 16px; overflow: hidden; box-shadow: 0 20px 60px rgba(0,0,0,0.3); }" +
            ".header { background: linear-gradient(135deg, rgb(15,52,96) 0%%, rgb(30,95,140) 50%%, rgb(74,144,226) 100%%); padding: 40px 30px; text-align: center; }" +
            ".header h1 { color: rgb(255,255,255); font-size: 28px; margin-bottom: 10px; }" +
            ".header p { color: rgba(255,255,255,0.9); font-size: 14px; }" +
            ".content { padding: 40px 30px; }" +
            ".greeting { font-size: 18px; color: rgb(51,51,51); margin-bottom: 20px; }" +
            ".message { color: rgb(102,102,102); line-height: 1.6; margin-bottom: 30px; }" +
            ".otp-box { background: linear-gradient(135deg, rgb(240,147,251) 0%%, rgb(245,87,108) 100%%); border-radius: 12px; padding: 30px; text-align: center; margin: 30px 0; box-shadow: 0 10px 30px rgba(245,87,108,0.3); }" +
            ".otp-label { color: rgb(255,255,255); font-size: 14px; text-transform: uppercase; letter-spacing: 2px; margin-bottom: 15px; }" +
            ".otp-code { font-size: 48px; font-weight: bold; color: rgb(255,255,255); letter-spacing: 8px; font-family: 'Courier New', monospace; text-shadow: 0 2px 10px rgba(0,0,0,0.2); }" +
            ".expiry { background: rgb(255,243,205); border-left: 4px solid rgb(255,193,7); padding: 15px; border-radius: 8px; margin: 20px 0; }" +
            ".expiry-text { color: rgb(133,100,4); font-size: 14px; }" +
            ".warning { background: rgb(248,215,218); border-left: 4px solid rgb(220,53,69); padding: 15px; border-radius: 8px; margin: 20px 0; }" +
            ".warning-text { color: rgb(114,28,36); font-size: 14px; }" +
            ".footer { background: rgb(248,249,250); padding: 30px; text-align: center; border-top: 1px solid rgb(233,236,239); }" +
            ".footer p { color: rgb(108,117,125); font-size: 13px; margin: 5px 0; }" +
            ".security-tips { background: rgb(231,243,255); border-radius: 8px; padding: 20px; margin: 20px 0; }" +
            ".security-tips h3 { color: rgb(15,52,96); font-size: 16px; margin-bottom: 15px; }" +
            ".security-tips ul { color: rgb(51,51,51); font-size: 14px; line-height: 1.8; padding-left: 20px; }" +
            ".icon { font-size: 48px; margin-bottom: 10px; }" +
            "</style>" +
            "</head>" +
            "<body>" +
            "<div class=\"container\">" +
            "<div class=\"header\">" +
            "<div class=\"icon\">🔐</div>" +
            "<h1>Security Verification</h1>" +
            "<p>Sri Lanka Bank - Secure Banking System</p>" +
            "</div>" +
            "<div class=\"content\">" +
            "<div class=\"greeting\">Hello %s! 👋</div>" +
            "<div class=\"message\">" +
            "We received a login request for your Sri Lanka Bank account. To ensure the security of your account, " +
            "please use the verification code below to complete your login." +
            "</div>" +
            "<div class=\"otp-box\">" +
            "<div class=\"otp-label\">Your Verification Code</div>" +
            "<div class=\"otp-code\">%s</div>" +
            "</div>" +
            "<div class=\"expiry\">" +
            "<div class=\"expiry-text\">" +
            "⏰ <strong>Important:</strong> This code will expire in <strong>10 minutes</strong>. " +
            "Please use it promptly to access your account." +
            "</div>" +
            "</div>" +
            "<div class=\"warning\">" +
            "<div class=\"warning-text\">" +
            "⚠️ <strong>Security Alert:</strong> If you didn't request this code, please ignore this email " +
            "and contact our support team immediately. Never share this code with anyone, including bank staff." +
            "</div>" +
            "</div>" +
            "<div class=\"security-tips\">" +
            "<h3>🛡️ Security Tips:</h3>" +
            "<ul>" +
            "<li>Never share your OTP code with anyone</li>" +
            "<li>Sri Lanka Bank will never ask for your OTP via phone or email</li>" +
            "<li>Always verify the URL before entering your credentials</li>" +
            "<li>Enable additional security features in your account settings</li>" +
            "</ul>" +
            "</div>" +
            "</div>" +
            "<div class=\"footer\">" +
            "<p><strong>Sri Lanka Bank - Online Banking System</strong></p>" +
            "<p>Secure • Reliable • Trusted</p>" +
            "<p>This is an automated message. Please do not reply to this email.</p>" +
            "<p>© 2024 Sri Lanka Bank. All rights reserved.</p>" +
            "</div>" +
            "</div>" +
            "</body>" +
            "</html>";
        
        return String.format(template, firstName, otpCode);
    }

    /**
     * Clean up expired OTPs (scheduled task)
     */
    @Transactional
    public void cleanupExpiredOtps() {
        loginOtpRepository.deleteExpiredOtps(LocalDateTime.now());
        log.info("Expired OTPs cleaned up");
    }
}
