package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.LoginRequest;
import com.bank.online_web_bank.dto.response.LoginResponse;
import com.bank.online_web_bank.entity.User;

import java.time.LocalDateTime;

public interface AuthService {
    
    // ========== CORE AUTHENTICATION ==========
    
    LoginResponse authenticateUser(LoginRequest loginRequest);

    void logout(String sessionId, Long userId);

    boolean validateSession(String sessionId);
    
    User getUserFromSession(String sessionId);
    
    // ========== PASSWORD MANAGEMENT ==========
    
    String generatePasswordResetToken(String email);
    
    boolean validatePasswordResetToken(String token);
    
    boolean resetPassword(String token, String newPassword);

    boolean changePassword(Long userId, String currentPassword, String newPassword);
    
    boolean isPasswordValid(String password);
    
    // ========== ACCOUNT SECURITY ==========
    
    boolean isAccountLocked(String email);

    int getRemainingLockoutTime(String email);

    void unlockAccount(String email, User unlockedBy);
    
    void recordFailedLoginAttempt(String email, String ipAddress);
    
    void resetFailedLoginAttempts(String email);
    
    // ========== SESSION MANAGEMENT ==========
    
    String createUserSession(User user, String ipAddress);
    
    LocalDateTime getSessionCreationTime(String sessionId);
    
    void invalidateSession(String sessionId);
    
    void extendSession(String sessionId);
    
    int getActiveSessionCount(Long userId);

    void invalidateAllUserSessions(Long userId);
    
    boolean isSessionExpired(String sessionId);
    
    // ========== VALIDATION & UTILITIES ==========
    
    boolean isValidEmail(String email);

    boolean userExists(String email);

    User getUserByEmail(String email);

    boolean validateCredentials(String email, String password);
    
    // ========== AUDIT LOGGING ==========

    void logAuthenticationEvent(User user, String eventType, String ipAddress, String userAgent, String details);

    Object getSessionExpirationTime(String sessionId);
}