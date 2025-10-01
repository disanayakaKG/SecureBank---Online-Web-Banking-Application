package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.LoginRequest;
import com.bank.online_web_bank.dto.response.LoginResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.UserStatus;
import com.bank.online_web_bank.exception.custom.AccountLockedException;
import com.bank.online_web_bank.exception.custom.InvalidCredentialsException;
import com.bank.online_web_bank.exception.custom.UserNotFoundException;
import com.bank.online_web_bank.repository.UserRepository;
import com.bank.online_web_bank.service.AuthService;
import com.bank.online_web_bank.service.AuditLogService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Slf4j
@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuditLogService auditLogService;
    
    // Session storage
    private final Map<String, UserSession> activeSessions = new ConcurrentHashMap<>();
    private final Map<String, Integer> failedLoginAttempts = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> accountLockTime = new ConcurrentHashMap<>();
    private final Map<String, String> passwordResetTokens = new ConcurrentHashMap<>();
    
    // Security configuration constants
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCKOUT_DURATION_MINUTES = 30;
    private static final int SESSION_TIMEOUT_MINUTES = 30;
    private static final int PASSWORD_MIN_LENGTH = 8;
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    /**
     * Inner class for session management
     */
    private static class UserSession {
        private final User user;
        private final String ipAddress;
        private final LocalDateTime createdAt;
        private LocalDateTime lastAccessTime;
        
        public UserSession(User user, String ipAddress) {
            this.user = user;
            this.ipAddress = ipAddress;
            this.createdAt = LocalDateTime.now();
            this.lastAccessTime = LocalDateTime.now();
        }
        
        // Getters
        public User getUser() { return user; }
        public String getIpAddress() { return ipAddress; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public LocalDateTime getLastAccessTime() { return lastAccessTime; }
        
        public void updateLastAccessTime() {
            this.lastAccessTime = LocalDateTime.now();
        }
        
        public boolean isExpired() {
            return lastAccessTime.isBefore(LocalDateTime.now().minusMinutes(SESSION_TIMEOUT_MINUTES));
        }
    }
    
    // ========== CORE AUTHENTICATION ==========
    
    @Override
    public LoginResponse authenticateUser(LoginRequest loginRequest) {
        try {
            // Validate input
            if (loginRequest == null || loginRequest.getEmail() == null || loginRequest.getPassword() == null) {
                throw new InvalidCredentialsException("Email and password are required");
            }
            
            String email = loginRequest.getEmail().toLowerCase().trim();
            String password = loginRequest.getPassword();
            
            // Validate email format
            if (!isValidEmail(email)) {
                recordFailedLoginAttempt(email, null);
                throw new InvalidCredentialsException("Invalid email format");
            }
            
            // Check if account is locked
            if (isAccountLocked(email)) {
                int remainingTime = getRemainingLockoutTime(email);
                throw new AccountLockedException("Account is locked. Try again in " + remainingTime + " minutes.");
            }
            
            // Find user
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> {
                        recordFailedLoginAttempt(email, null);
                        return new UserNotFoundException("User not found with email: " + email);
                    });
            
            // Validate password
            if (!passwordEncoder.matches(password, user.getPassword())) {
                recordFailedLoginAttempt(email, null);
                throw new InvalidCredentialsException("Invalid password");
            }
            
            // Check user status
            if (user.getStatus() == UserStatus.SUSPENDED) {
                throw new AccountLockedException("Account is suspended. Please contact support.");
            }
            
            if (user.getStatus() == UserStatus.INACTIVE) {
                throw new AccountLockedException("Account is inactive. Please contact support.");
            }
            
            // Authentication successful - reset failed attempts
            resetFailedLoginAttempts(email);
            
            // Create session
            String sessionId = createUserSession(user, null);
            
            // Update last login
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            
            // Log successful authentication
            logAuthenticationEvent(user, "LOGIN_SUCCESS", null, null, 
                "User successfully authenticated");
            
            // Build response
            return LoginResponse.builder()
                    .userId(user.getUserId())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .status(user.getStatus())
                    .sessionId(sessionId)
                    .loginTime(LocalDateTime.now())
                    .sessionExpiresAt(LocalDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES))
                    .twoFactorEnabled(user.getTwoFactorEnabled())
                    .requiresPasswordChange(false) // Can be enhanced with password age checking
                    .sessionTimeoutMinutes(SESSION_TIMEOUT_MINUTES)
                    .rememberMe(loginRequest.isRememberMe())
                    .build();
                    
        } catch (Exception e) {
            log.error("Authentication failed for email: {} - {}", loginRequest.getEmail(), e.getMessage());
            throw e;
        }
    }
    
    @Override
    public void logout(String sessionId, Long userId) {
        try {
            if (sessionId != null) {
                UserSession session = activeSessions.remove(sessionId);
                if (session != null) {
                    logAuthenticationEvent(session.getUser(), "LOGOUT", session.getIpAddress(), null, 
                        "User logged out successfully");
                    log.info("User logged out: {}", session.getUser().getEmail());
                }
            }
        } catch (Exception e) {
            log.error("Error during logout: {}", e.getMessage());
        }
    }
    
    @Override
    public boolean validateSession(String sessionId) {
        return validateSession(sessionId, null);
    }
    
    /**
     * Validate session with optional IP address verification for enhanced security
     */
    public boolean validateSession(String sessionId, String currentIpAddress) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return false;
        }
        
        UserSession session = activeSessions.get(sessionId);
        if (session == null) {
            return false;
        }
        
        if (session.isExpired()) {
            activeSessions.remove(sessionId);
            logAuthenticationEvent(session.getUser(), "SESSION_EXPIRED", session.getIpAddress(), null, 
                "Session expired");
            return false;
        }
        
        // Optional: Validate IP address for enhanced security (can be enabled/disabled)
        if (currentIpAddress != null && session.getIpAddress() != null && 
            !session.getIpAddress().equals(currentIpAddress)) {
            logAuthenticationEvent(session.getUser(), "SESSION_IP_MISMATCH", currentIpAddress, null, 
                "Session IP mismatch - Session IP: " + session.getIpAddress() + ", Current IP: " + currentIpAddress);
            // For now, we'll log but not invalidate (can be made stricter if needed)
        }
        
        // Update last access time for active session
        session.updateLastAccessTime();
        return true;
    }
    
    @Override
    public User getUserFromSession(String sessionId) {
        if (!validateSession(sessionId)) {
            return null;
        }
        
        UserSession session = activeSessions.get(sessionId);
        return session != null ? session.getUser() : null;
    }
    
    // ========== PASSWORD MANAGEMENT ==========
    
    @Override
    public String generatePasswordResetToken(String email) {
        try {
            if (!userExists(email)) {
                throw new UserNotFoundException("User not found with email: " + email);
            }
            
            String token = UUID.randomUUID().toString();
            passwordResetTokens.put(token, email.toLowerCase());
            
            User user = getUserByEmail(email);
            logAuthenticationEvent(user, "PASSWORD_RESET_REQUEST", null, null, 
                "Password reset token generated");
            
            log.info("Password reset token generated for: {}", email);
            return token;
            
        } catch (Exception e) {
            log.error("Error generating password reset token: {}", e.getMessage());
            throw e;
        }
    }
    
    @Override
    public boolean validatePasswordResetToken(String token) {
        return token != null && passwordResetTokens.containsKey(token);
    }
    
    @Override
    public boolean resetPassword(String token, String newPassword) {
        try {
            if (!validatePasswordResetToken(token)) {
                return false;
            }
            
            if (!isPasswordValid(newPassword)) {
                throw new InvalidCredentialsException("Password does not meet security requirements");
            }
            
            String email = passwordResetTokens.remove(token);
            User user = getUserByEmail(email);
            
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
            
            // Invalidate all sessions for this user
            invalidateAllUserSessions(user.getUserId());
            
            logAuthenticationEvent(user, "PASSWORD_RESET", null, null, 
                "Password reset successfully");
            
            log.info("Password reset successfully for: {}", email);
            return true;
            
        } catch (Exception e) {
            log.error("Error resetting password: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
            
            // Validate current password
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new InvalidCredentialsException("Current password is incorrect");
            }
            
            // Validate new password
            if (!isPasswordValid(newPassword)) {
                throw new InvalidCredentialsException("New password does not meet security requirements");
            }
            
            // Update password
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
            
            logAuthenticationEvent(user, "PASSWORD_CHANGE", null, null, 
                "Password changed successfully");
            
            log.info("Password changed for user: {}", user.getEmail());
            return true;
            
        } catch (Exception e) {
            log.error("Error changing password: {}", e.getMessage());
            throw e;
        }
    }
    
    @Override
    public boolean isPasswordValid(String password) {
        if (password == null || password.length() < PASSWORD_MIN_LENGTH) {
            return false;
        }
        
        // Must contain at least one uppercase letter
        if (!password.matches(".*[A-Z].*")) return false;
        
        // Must contain at least one lowercase letter
        if (!password.matches(".*[a-z].*")) return false;
        
        // Must contain at least one digit
        if (!password.matches(".*\\d.*")) return false;
        
        // Must contain at least one special character
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) return false;
        
        // Must not contain common patterns
        if (password.toLowerCase().contains("password")) return false;
        if (password.toLowerCase().contains("123456")) return false;
        
        return true;
    }
    
    // ========== ACCOUNT SECURITY ==========
    
    @Override
    public boolean isAccountLocked(String email) {
        String emailKey = email.toLowerCase();
        LocalDateTime lockTime = accountLockTime.get(emailKey);
        
        if (lockTime == null) {
            return false;
        }
        
        // Check if lockout period has expired
        if (lockTime.isBefore(LocalDateTime.now().minusMinutes(LOCKOUT_DURATION_MINUTES))) {
            // Lockout expired, remove from maps
            accountLockTime.remove(emailKey);
            failedLoginAttempts.remove(emailKey);
            return false;
        }
        
        return true;
    }
    
    @Override
    public int getRemainingLockoutTime(String email) {
        String emailKey = email.toLowerCase();
        LocalDateTime lockTime = accountLockTime.get(emailKey);
        
        if (lockTime == null) {
            return 0;
        }
        
        LocalDateTime unlockTime = lockTime.plusMinutes(LOCKOUT_DURATION_MINUTES);
        LocalDateTime now = LocalDateTime.now();
        
        if (now.isAfter(unlockTime)) {
            return 0;
        }
        
        // Calculate remaining minutes
        return (int) (LOCKOUT_DURATION_MINUTES - 
            java.time.Duration.between(lockTime, now).toMinutes());
    }
    
    @Override
    public void unlockAccount(String email, User unlockedBy) {
        try {
            String emailKey = email.toLowerCase();
            accountLockTime.remove(emailKey);
            failedLoginAttempts.remove(emailKey);
            
            User user = getUserByEmail(email);
            logAuthenticationEvent(user, "ACCOUNT_UNLOCKED", null, null, 
                "Account unlocked by " + unlockedBy.getEmail());
            
            log.info("Account unlocked: {} by: {}", email, unlockedBy.getEmail());
        } catch (Exception e) {
            log.error("Error unlocking account: {}", e.getMessage());
        }
    }
    
    @Override
    public void recordFailedLoginAttempt(String email, String ipAddress) {
        try {
            String emailKey = email.toLowerCase();
            Integer attempts = failedLoginAttempts.getOrDefault(emailKey, 0);
            attempts++;
            failedLoginAttempts.put(emailKey, attempts);
            
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                accountLockTime.put(emailKey, LocalDateTime.now());
                log.warn("Account locked due to {} failed attempts: {}", attempts, email);
            }
            
            User user = userRepository.findByEmail(emailKey).orElse(null);
            logAuthenticationEvent(user, "LOGIN_FAILED", ipAddress, null, 
                "Failed login attempt " + attempts + "/" + MAX_FAILED_ATTEMPTS);
                
        } catch (Exception e) {
            log.error("Error recording failed login attempt: {}", e.getMessage());
        }
    }
    
    @Override
    public void resetFailedLoginAttempts(String email) {
        String emailKey = email.toLowerCase();
        failedLoginAttempts.remove(emailKey);
        accountLockTime.remove(emailKey);
    }
    
    // ========== SESSION MANAGEMENT ==========
    
    @Override
    public String createUserSession(User user, String ipAddress) {
        String sessionId = UUID.randomUUID().toString();
        UserSession session = new UserSession(user, ipAddress);
        activeSessions.put(sessionId, session);
        
        log.info("Session created for user: {}", user.getEmail());
        return sessionId;
    }
    
    @Override
    public LocalDateTime getSessionCreationTime(String sessionId) {
        UserSession session = activeSessions.get(sessionId);
        return session != null ? session.getCreatedAt() : null;
    }
    
    @Override
    public void invalidateSession(String sessionId) {
        UserSession session = activeSessions.remove(sessionId);
        if (session != null) {
            logAuthenticationEvent(session.getUser(), "SESSION_INVALIDATED", session.getIpAddress(), null, 
                "Session manually invalidated");
        }
    }
    
    @Override
    public void extendSession(String sessionId) {
        UserSession session = activeSessions.get(sessionId);
        if (session != null) {
            session.updateLastAccessTime();
        }
    }
    
    @Override
    public int getActiveSessionCount(Long userId) {
        return (int) activeSessions.values().stream()
                .filter(session -> session.getUser().getUserId().equals(userId))
                .count();
    }
    
    @Override
    public void invalidateAllUserSessions(Long userId) {
        activeSessions.entrySet().removeIf(entry -> 
                entry.getValue().getUser().getUserId().equals(userId));
        
        log.info("All sessions invalidated for user ID: {}", userId);
    }
    
    @Override
    public boolean isSessionExpired(String sessionId) {
        UserSession session = activeSessions.get(sessionId);
        return session == null || session.isExpired();
    }
    
    // ========== VALIDATION & UTILITIES ==========
    
    @Override
    public boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    @Override
    public boolean userExists(String email) {
        return userRepository.findByEmail(email.toLowerCase()).isPresent();
    }
    
    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
    }
    @Override
    public Object getSessionExpirationTime(String sessionId) {
        UserSession session = activeSessions.get(sessionId);
        if (session == null) {
            return null;
        }
        return session.getLastAccessTime().plusMinutes(SESSION_TIMEOUT_MINUTES);
    }

    @Override
    public boolean validateCredentials(String email, String password) {
        try {
            User user = getUserByEmail(email);
            return passwordEncoder.matches(password, user.getPassword());
        } catch (Exception e) {
            return false;
        }
    }
    
    // ========== AUDIT LOGGING ==========
    
    @Override
    public void logAuthenticationEvent(User user, String eventType, String ipAddress, String userAgent, String details) {
        try {
            String logEntry = String.format("[%s] %s - User: %s, IP: %s, Details: %s",
                    LocalDateTime.now(),
                    eventType,
                    user != null ? user.getEmail() : "Unknown",
                    ipAddress != null ? ipAddress : "Unknown",
                    details != null ? details : "");
            
                    
            log.info("AUTH_EVENT: {}", logEntry);


            if (auditLogService != null) {
                auditLogService.createAuditLog(user, eventType, details, ipAddress);
            }
            
        } catch (Exception e) {
            log.error("Error logging authentication event: {}", e.getMessage());
        }
    }
}