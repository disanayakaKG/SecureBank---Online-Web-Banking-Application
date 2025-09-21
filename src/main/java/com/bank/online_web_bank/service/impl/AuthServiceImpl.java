package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.LoginRequest;
import com.bank.online_web_bank.dto.response.LoginResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.service.AuthService;
import com.bank.online_web_bank.repository.UserRepository;
import com.bank.online_web_bank.mapper.UserMapper;
import com.bank.online_web_bank.exception.custom.InvalidCredentialsException;
import com.bank.online_web_bank.exception.custom.AccountLockedException;
import com.bank.online_web_bank.exception.custom.UserNotFoundException;
import com.bank.online_web_bank.enums.UserStatus;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AuthServiceImpl - Complete authentication service implementation
 * University Level Banking System with Sri Lankan context
 */
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    // In-memory session storage (in production, use Redis or database)
    private final Map<String, SessionInfo> activeSessions = new ConcurrentHashMap<>();
    private final Map<String, Integer> failedAttempts = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> accountLocks = new ConcurrentHashMap<>();
    private final Map<String, String> passwordResetTokens = new ConcurrentHashMap<>();
    
    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final int LOCK_DURATION_MINUTES = 30;
    private static final int SESSION_TIMEOUT_MINUTES = 30;
    
    // Inner class for session management
    private static class SessionInfo {
        private final Long userId;
        private final LocalDateTime createdAt;
        private LocalDateTime lastAccessedAt;
        private final String ipAddress;
        
        public SessionInfo(Long userId, String ipAddress) {
            this.userId = userId;
            this.ipAddress = ipAddress;
            this.createdAt = LocalDateTime.now();
            this.lastAccessedAt = LocalDateTime.now();
        }
        
        // Getters and setters
        public Long getUserId() { return userId; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public LocalDateTime getLastAccessedAt() { return lastAccessedAt; }
        public String getIpAddress() { return ipAddress; }
        public void updateLastAccessed() { this.lastAccessedAt = LocalDateTime.now(); }
    }

    @Override
    public LoginResponse authenticateUser(LoginRequest loginRequest) {
        String email = loginRequest.getEmail().toLowerCase();
        
        // Check if account is locked
        if (isAccountLocked(email)) {
            throw new AccountLockedException(email, accountLocks.get(email));
        }
        
        // Find user by email
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        
        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            recordFailedLoginAttempt(email, loginRequest.getIpAddress());
            throw new InvalidCredentialsException("Invalid email or password");
        }
        
        // Check user status
        if (!user.canLogin()) {
            throw new AccountLockedException("Account is " + user.getStatus().getDisplayName());
        }
        
        // Reset failed attempts on successful login
        resetFailedLoginAttempts(email);
        
        // Create session
        String sessionId = createUserSession(user, loginRequest.getIpAddress());
        
        // Log successful authentication
        logAuthenticationEvent(user, "LOGIN_SUCCESS", loginRequest.getIpAddress(), 
                             loginRequest.getUserAgent(), "Successful login");
        
        // Create and return login response
        return UserMapper.toLoginResponse(user, sessionId, loginRequest.isRememberMe(), 
                                        loginRequest.isRememberMe() ? 7 * 24 * 60 : SESSION_TIMEOUT_MINUTES);
    }

    @Override
    public String createUserSession(User user, String ipAddress) {
        String sessionId = UUID.randomUUID().toString();
        SessionInfo sessionInfo = new SessionInfo(user.getUserId(), ipAddress);
        activeSessions.put(sessionId, sessionInfo);
        return sessionId;
    }

    @Override
    public void recordFailedLoginAttempt(String username, String ipAddress) {
        int attempts = failedAttempts.getOrDefault(username, 0) + 1;
        failedAttempts.put(username, attempts);
        
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES);
            accountLocks.put(username, lockUntil);
            
            // Log account lock
            System.out.println("SECURITY ALERT: Account " + username + " locked due to " + 
                             attempts + " failed login attempts from IP: " + ipAddress);
        }
    }

    @Override
    public void resetFailedLoginAttempts(String username) {
        failedAttempts.remove(username);
        accountLocks.remove(username);
    }

    @Override
    public boolean isAccountLocked(String username) {
        LocalDateTime lockUntil = accountLocks.get(username);
        if (lockUntil == null) {
            return false;
        }
        
        if (LocalDateTime.now().isAfter(lockUntil)) {
            // Lock expired, remove it
            accountLocks.remove(username);
            failedAttempts.remove(username);
            return false;
        }
        
        return true;
    }

    @Override
    public void lockUserAccount(String username, String reason, User adminUser) {
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
        
        user.setStatus(UserStatus.SUSPENDED);
        userRepository.save(user);
        
        // Lock for extended period
        accountLocks.put(username, LocalDateTime.now().plusDays(30));
        
        logAuthenticationEvent(user, "ACCOUNT_LOCKED", null, null, 
                             "Account locked by " + adminUser.getEmail() + ". Reason: " + reason);
    }

    @Override
    public void unlockUserAccount(String username, User adminUser) {
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
        
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        
        accountLocks.remove(username);
        failedAttempts.remove(username);
        
        logAuthenticationEvent(user, "ACCOUNT_UNLOCKED", null, null, 
                             "Account unlocked by " + adminUser.getEmail());
    }

    @Override
    public User getUserFromSession(String sessionToken) {
        SessionInfo sessionInfo = activeSessions.get(sessionToken);
        if (sessionInfo == null || isSessionExpired(sessionToken)) {
            return null;
        }
        
        sessionInfo.updateLastAccessed();
        return userRepository.findById(sessionInfo.getUserId()).orElse(null);
    }

    @Override
    public boolean validateSession(String sessionToken) {
        if (sessionToken == null || sessionToken.trim().isEmpty()) {
            return false;
        }
        
        SessionInfo sessionInfo = activeSessions.get(sessionToken);
        if (sessionInfo == null) {
            return false;
        }
        
        if (isSessionExpired(sessionToken)) {
            invalidateSession(sessionToken);
            return false;
        }
        
        sessionInfo.updateLastAccessed();
        return true;
    }

    @Override
    public boolean isSessionExpired(String sessionToken) {
        SessionInfo sessionInfo = activeSessions.get(sessionToken);
        if (sessionInfo == null) {
            return true;
        }
        
        LocalDateTime expiryTime = sessionInfo.getLastAccessedAt().plusMinutes(SESSION_TIMEOUT_MINUTES);
        return LocalDateTime.now().isAfter(expiryTime);
    }

    @Override
    public void logout(String sessionToken, Long userId) {
        if (sessionToken != null) {
            SessionInfo sessionInfo = activeSessions.get(sessionToken);
            if (sessionInfo != null) {
                User user = userRepository.findById(userId).orElse(null);
                if (user != null) {
                    logAuthenticationEvent(user, "LOGOUT", sessionInfo.getIpAddress(), null, "User logout");
                }
                invalidateSession(sessionToken);
            }
        }
    }

    @Override
    public void invalidateSession(String sessionToken) {
        activeSessions.remove(sessionToken);
    }

    @Override
    public void invalidateAllUserSessions(Long userId) {
        activeSessions.entrySet().removeIf(entry -> entry.getValue().getUserId().equals(userId));
    }

    @Override
    public int getActiveSessionCount(Long userId) {
        return (int) activeSessions.values().stream()
            .filter(session -> session.getUserId().equals(userId))
            .count();
    }

    @Override
    public LocalDateTime getSessionCreationTime(String sessionToken) {
        SessionInfo sessionInfo = activeSessions.get(sessionToken);
        return sessionInfo != null ? sessionInfo.getCreatedAt() : null;
    }

    @Override
    public void extendSession(String sessionToken) {
        SessionInfo sessionInfo = activeSessions.get(sessionToken);
        if (sessionInfo != null) {
            sessionInfo.updateLastAccessed();
        }
    }

    @Override
    public String generatePasswordResetToken(String email) {
        User user = userRepository.findByEmail(email.toLowerCase())
            .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        
        String token = UUID.randomUUID().toString();
        passwordResetTokens.put(token, email.toLowerCase());
        
        logAuthenticationEvent(user, "PASSWORD_RESET_REQUESTED", null, null, 
                             "Password reset token generated");
        
        return token;
    }

    @Override
    public boolean verifyPasswordResetToken(String token) {
        return passwordResetTokens.containsKey(token);
    }

    @Override
    public boolean resetPassword(String token, String newPassword) {
        String email = passwordResetTokens.get(token);
        if (email == null) {
            return false;
        }
        
        if (!isValidBankingPassword(newPassword)) {
            return false;
        }
        
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return false;
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        passwordResetTokens.remove(token);
        invalidateAllUserSessions(user.getUserId());
        
        logAuthenticationEvent(user, "PASSWORD_RESET", null, null, "Password reset completed");
        
        return true;
    }

    @Override
    public boolean isValidBankingPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        // Banking password requirements
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$");
    }

    @Override
    public boolean hasRolePermission(User user, String permission) {
        if (user == null || permission == null) {
            return false;
        }
        
        switch (permission.toUpperCase()) {
            case "MANAGE_STAFF":
                return user.canManageStaff();
            case "PROCESS_TRANSACTIONS":
                return user.canProcessTransactions();
            case "MANAGE_LOANS":
                return user.getRole().canManageLoans();
            case "ACCESS_REPORTS":
                return user.getRole().canAccessReports();
            case "MANAGE_SYSTEM":
                return user.getRole().canManageSystem();
            case "PROVIDE_SUPPORT":
                return user.getRole().canProvideSupport();
            default:
                return false;
        }
    }

    @Override
    public boolean canPerformBankingAction(User user, String action) {
        if (user == null || !user.isActive()) {
            return false;
        }
        
        switch (action.toUpperCase()) {
            case "TRANSFER_MONEY":
                return user.isCustomer() || user.canProcessTransactions();
            case "VIEW_ACCOUNT_BALANCE":
                return user.isCustomer() || user.isStaff();
            case "APPLY_FOR_LOAN":
                return user.isCustomer();
            case "APPROVE_LOAN":
                return user.getRole().canManageLoans();
            case "CREATE_ACCOUNT":
                return user.canProcessTransactions();
            case "VIEW_ALL_ACCOUNTS":
                return user.isStaff();
            case "MANAGE_BENEFICIARIES":
                return user.isCustomer();
            case "PROCESS_SUPPORT_TICKET":
                return user.getRole().canProvideSupport();
            default:
                return false;
        }
    }

    @Override
    public void logAuthenticationEvent(User user, String eventType, String ipAddress, 
                                     String userAgent, String details) {
        // Simple console logging (in production, use proper logging framework)
        System.out.printf("[AUTH LOG] %s | User: %s (%s) | Event: %s | IP: %s | Details: %s%n",
                         LocalDateTime.now(), 
                         user.getEmail(), 
                         user.getRole().getDisplayName(),
                         eventType, 
                         ipAddress != null ? ipAddress : "N/A", 
                         details != null ? details : "N/A");
    }
}
