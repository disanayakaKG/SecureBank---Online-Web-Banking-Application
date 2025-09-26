package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.LoginRequest;
import com.bank.online_web_bank.dto.response.LoginResponse;
import com.bank.online_web_bank.entity.User;

import java.time.LocalDateTime;

/**
 * AuthService Interface - University Level Session-Based Authentication
 * Comprehensive authentication service without JWT tokens
 * Uses HTTP sessions and in-memory session management
 */
public interface AuthService {
    
    // ========== CORE AUTHENTICATION ==========
    
    /**
     * Authenticate user with email and password
     */
    LoginResponse authenticateUser(LoginRequest loginRequest);
    
    /**
     * Logout user and invalidate session
     */
    void logout(String sessionId, Long userId);
    
    /**
     * Validate if session is still active and valid
     */
    boolean validateSession(String sessionId);
    
    /**
     * Get user from active session
     */
    User getUserFromSession(String sessionId);
    
    // ========== PASSWORD MANAGEMENT ==========
    
    /**
     * Generate password reset token
     */
    String generatePasswordResetToken(String email);
    
    /**
     * Validate password reset token
     */
    boolean validatePasswordResetToken(String token);
    
    /**
     * Reset password using token
     */
    boolean resetPassword(String token, String newPassword);
    
    /**
     * Change password for authenticated user
     */
    boolean changePassword(Long userId, String currentPassword, String newPassword);
    
    /**
     * Validate password strength
     */
    boolean isPasswordValid(String password);
    
    // ========== ACCOUNT SECURITY ==========
    
    /**
     * Check if account is locked due to failed attempts
     */
    boolean isAccountLocked(String email);
    
    /**
     * Get remaining lockout time in minutes
     */
    int getRemainingLockoutTime(String email);
    
    /**
     * Unlock user account (admin function)
     */
    void unlockAccount(String email, User unlockedBy);
    
    /**
     * Record failed login attempt
     */
    void recordFailedLoginAttempt(String email, String ipAddress);
    
    /**
     * Reset failed login attempts
     */
    void resetFailedLoginAttempts(String email);
    
    // ========== SESSION MANAGEMENT ==========
    
    /**
     * Create new user session
     */
    String createUserSession(User user, String ipAddress);
    
    /**
     * Get session creation time
     */
    LocalDateTime getSessionCreationTime(String sessionId);
    
    /**
     * Invalidate specific session
     */
    void invalidateSession(String sessionId);
    
    /**
     * Extend session timeout
     */
    void extendSession(String sessionId);
    
    /**
     * Get count of active sessions for user
     */
    int getActiveSessionCount(Long userId);
    
    /**
     * Invalidate all sessions for user
     */
    void invalidateAllUserSessions(Long userId);
    
    /**
     * Check if session is expired
     */
    boolean isSessionExpired(String sessionId);
    
    // ========== VALIDATION & UTILITIES ==========
    
    /**
     * Validate email format
     */
    boolean isValidEmail(String email);
    
    /**
     * Check if user exists
     */
    boolean userExists(String email);
    
    /**
     * Get user by email
     */
    User getUserByEmail(String email);
    
    /**
     * Validate user credentials
     */
    boolean validateCredentials(String email, String password);
    
    // ========== AUDIT LOGGING ==========

    void logAuthenticationEvent(User user, String eventType, String ipAddress, String userAgent, String details);

    Object getSessionExpirationTime(String sessionId);
}