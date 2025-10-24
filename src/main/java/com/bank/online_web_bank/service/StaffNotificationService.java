package com.bank.online_web_bank.service;

import com.bank.online_web_bank.enums.UserRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

/**
 * Service for sending email notifications to newly created staff members
 */
@Slf4j
@Service
public class StaffNotificationService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.mail.from-name:Sri Lanka Bank System}")
    private String fromName;

    /**
     * Send welcome email to newly created staff member
     * 
     * @param email Staff member's email address
     * @param firstName Staff member's first name
     * @param lastName Staff member's last name
     * @param role Staff member's role
     * @param tempPassword Temporary password assigned
     */
    public void sendStaffWelcomeEmail(String email, String firstName, String lastName, 
                                      UserRole role, String tempPassword) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(email);
            helper.setSubject("🎉 Welcome to Sri Lanka Bank - Staff Portal Access");

            String htmlContent = buildStaffWelcomeEmail(firstName, lastName, email, role, tempPassword);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Staff welcome email sent successfully to: {}", email);

        } catch (Exception e) {
            log.error("Failed to send staff welcome email to {}: {}", email, e.getMessage());
            // Don't throw exception - staff creation should succeed even if email fails
        }
    }

    /**
     * Build HTML email template for staff welcome notification
     */
    private String buildStaffWelcomeEmail(String firstName, String lastName, String email, 
                                          UserRole role, String tempPassword) {
        String fullName = firstName + " " + lastName;
        String roleDisplay = getRoleDisplayName(role);
        String portalUrl = "http://localhost:8080/staff/login"; // Update with actual domain in production
        
        String template = "<!DOCTYPE html>" +
            "<html>" +
            "<head>" +
            "<meta charset=\"UTF-8\">" +
            "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
            "<style>" +
            "* { margin: 0; padding: 0; box-sizing: border-box; }" +
            "body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(135deg, rgb(15,52,96) 0%%, rgb(30,95,140) 50%%, rgb(74,144,226) 100%%); padding: 20px; }" +
            ".container { max-width: 650px; margin: 0 auto; background: rgb(255,255,255); border-radius: 16px; overflow: hidden; box-shadow: 0 20px 60px rgba(0,0,0,0.3); }" +
            ".header { background: linear-gradient(135deg, rgb(15,52,96) 0%%, rgb(30,95,140) 50%%, rgb(74,144,226) 100%%); padding: 40px 30px; text-align: center; }" +
            ".header-icon { font-size: 64px; margin-bottom: 15px; }" +
            ".header h1 { color: rgb(255,255,255); font-size: 32px; margin-bottom: 10px; font-weight: 600; }" +
            ".header p { color: rgba(255,255,255,0.95); font-size: 16px; }" +
            ".content { padding: 40px 35px; }" +
            ".welcome-box { background: linear-gradient(135deg, rgb(240,147,251) 0%%, rgb(245,87,108) 100%%); border-radius: 12px; padding: 25px; text-align: center; margin-bottom: 30px; }" +
            ".welcome-text { color: rgb(255,255,255); font-size: 22px; font-weight: 600; }" +
            ".info-section { margin: 25px 0; }" +
            ".info-label { color: rgb(102,102,102); font-size: 13px; text-transform: uppercase; letter-spacing: 1px; margin-bottom: 8px; font-weight: 600; }" +
            ".info-value { background: rgb(248,249,250); padding: 15px; border-radius: 8px; font-size: 16px; color: rgb(51,51,51); border-left: 4px solid rgb(74,144,226); font-family: 'Courier New', monospace; word-break: break-all; }" +
            ".credentials-box { background: rgb(255,243,205); border: 2px solid rgb(255,193,7); border-radius: 12px; padding: 25px; margin: 30px 0; }" +
            ".credentials-title { color: rgb(133,100,4); font-size: 18px; font-weight: 600; margin-bottom: 20px; display: flex; align-items: center; gap: 10px; }" +
            ".credential-row { display: flex; justify-content: space-between; align-items: center; margin: 15px 0; padding: 12px; background: rgb(255,255,255); border-radius: 8px; }" +
            ".credential-label { color: rgb(102,102,102); font-weight: 600; }" +
            ".credential-value { color: rgb(15,52,96); font-family: 'Courier New', monospace; font-weight: 700; font-size: 15px; }" +
            ".btn-container { text-align: center; margin: 35px 0; }" +
            ".login-btn { display: inline-block; background: linear-gradient(135deg, rgb(15,52,96), rgb(30,95,140)); color: rgb(255,255,255); padding: 16px 40px; border-radius: 10px; text-decoration: none; font-size: 16px; font-weight: 600; box-shadow: 0 8px 20px rgba(15,52,96,0.3); transition: transform 0.3s ease; }" +
            ".login-btn:hover { transform: translateY(-2px); }" +
            ".warning-box { background: rgb(254,243,242); border-left: 4px solid rgb(220,53,69); padding: 20px; border-radius: 8px; margin: 25px 0; }" +
            ".warning-title { color: rgb(114,28,36); font-weight: 600; margin-bottom: 10px; display: flex; align-items: center; gap: 8px; }" +
            ".warning-text { color: rgb(114,28,36); font-size: 14px; line-height: 1.6; }" +
            ".steps-box { background: rgb(231,243,255); border-radius: 12px; padding: 25px; margin: 25px 0; }" +
            ".steps-title { color: rgb(15,52,96); font-size: 18px; font-weight: 600; margin-bottom: 20px; }" +
            ".step { display: flex; margin: 15px 0; }" +
            ".step-number { background: rgb(74,144,226); color: rgb(255,255,255); width: 32px; height: 32px; border-radius: 50%%; display: flex; align-items: center; justify-content: center; font-weight: 600; flex-shrink: 0; margin-right: 15px; }" +
            ".step-text { color: rgb(51,51,51); line-height: 1.8; font-size: 15px; }" +
            ".footer { background: rgb(248,249,250); padding: 30px; text-align: center; border-top: 1px solid rgb(233,236,239); }" +
            ".footer p { color: rgb(108,117,125); font-size: 13px; margin: 5px 0; }" +
            ".footer-logo { color: rgb(15,52,96); font-weight: 700; font-size: 16px; }" +
            ".divider { height: 1px; background: rgb(233,236,239); margin: 30px 0; }" +
            "</style>" +
            "</head>" +
            "<body>" +
            "<div class=\"container\">" +
            "<div class=\"header\">" +
            "<div class=\"header-icon\">👨‍💼</div>" +
            "<h1>Welcome to Our Team!</h1>" +
            "<p>Sri Lanka Bank - Staff Portal</p>" +
            "</div>" +
            "<div class=\"content\">" +
            "<div class=\"welcome-box\">" +
            "<div class=\"welcome-text\">Hello %s! 🎉</div>" +
            "</div>" +
            "<p style=\"color: rgb(51,51,51); font-size: 16px; line-height: 1.8; margin-bottom: 25px;\">" +
            "Congratulations! You have been successfully assigned to the <strong>%s</strong> position at Sri Lanka Bank. " +
            "We're excited to have you join our team and contribute to delivering exceptional banking services." +
            "</p>" +
            "<div class=\"divider\"></div>" +
            "<div class=\"info-section\">" +
            "<div class=\"info-label\">📧 Your Email Address</div>" +
            "<div class=\"info-value\">%s</div>" +
            "</div>" +
            "<div class=\"info-section\">" +
            "<div class=\"info-label\">👤 Your Role</div>" +
            "<div class=\"info-value\">%s</div>" +
            "</div>" +
            "<div class=\"credentials-box\">" +
            "<div class=\"credentials-title\">🔐 Your Login Credentials</div>" +
            "<div class=\"credential-row\">" +
            "<span class=\"credential-label\">Username (Email):</span>" +
            "<span class=\"credential-value\">%s</span>" +
            "</div>" +
            "<div class=\"credential-row\">" +
            "<span class=\"credential-label\">Temporary Password:</span>" +
            "<span class=\"credential-value\">%s</span>" +
            "</div>" +
            "</div>" +
            "<div class=\"warning-box\">" +
            "<div class=\"warning-title\">⚠️ Important Security Notice</div>" +
            "<div class=\"warning-text\">" +
            "This is a <strong>temporary password</strong>. For security reasons, you will be required to change " +
            "this password on your first login. Please choose a strong password that includes uppercase letters, " +
            "lowercase letters, numbers, and special characters." +
            "</div>" +
            "</div>" +
            "<div class=\"steps-box\">" +
            "<div class=\"steps-title\">📋 Next Steps to Get Started</div>" +
            "<div class=\"step\">" +
            "<div class=\"step-number\">1</div>" +
            "<div class=\"step-text\">Click the \"Access Staff Portal\" button below or visit the staff login page</div>" +
            "</div>" +
            "<div class=\"step\">" +
            "<div class=\"step-number\">2</div>" +
            "<div class=\"step-text\">Enter your email address and temporary password</div>" +
            "</div>" +
            "<div class=\"step\">" +
            "<div class=\"step-number\">3</div>" +
            "<div class=\"step-text\">You'll be prompted to create a new secure password</div>" +
            "</div>" +
            "<div class=\"step\">" +
            "<div class=\"step-number\">4</div>" +
            "<div class=\"step-text\">Complete your profile setup and familiarize yourself with the dashboard</div>" +
            "</div>" +
            "</div>" +
            "<div class=\"btn-container\">" +
            "<a href=\"%s\" class=\"login-btn\">🚀 Access Staff Portal</a>" +
            "</div>" +
            "<div class=\"divider\"></div>" +
            "<p style=\"color: rgb(102,102,102); font-size: 14px; line-height: 1.6; text-align: center;\">" +
            "If you have any questions or need assistance, please contact our IT support team or your supervisor." +
            "</p>" +
            "</div>" +
            "<div class=\"footer\">" +
            "<p class=\"footer-logo\">Sri Lanka Bank</p>" +
            "<p>Secure • Professional • Trusted</p>" +
            "<p style=\"margin-top: 15px;\">This is an automated message. Please do not reply to this email.</p>" +
            "<p>© 2024 Sri Lanka Bank. All rights reserved.</p>" +
            "</div>" +
            "</div>" +
            "</body>" +
            "</html>";
        
        return String.format(template, 
            fullName,           // Welcome message
            roleDisplay,        // Position name
            email,              // Email address display
            roleDisplay,        // Role display
            email,              // Username in credentials
            tempPassword,       // Temporary password
            portalUrl          // Login button URL
        );
    }

    /**
     * Convert UserRole enum to display-friendly name
     */
    private String getRoleDisplayName(UserRole role) {
        switch (role) {
            case BANK_MANAGER:
                return "Bank Manager";
            case CASHIER:
                return "Cashier";
            case LOAN_MANAGER:
                return "Loan Manager";
            case CUSTOMER_SUPPORT:
                return "Customer Support Representative";
            case IT_PERSONNEL:
                return "IT Personnel";
            default:
                return role.name().replace("_", " ");
        }
    }
}
