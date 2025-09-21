package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.LoginRequest;
import com.bank.online_web_bank.dto.response.LoginResponse;
import com.bank.online_web_bank.entity.User;

/**
 * AuthService Interface - Session-Based Authentication
 * Uses HTTP sessions and cookies instead of JWT tokens
 */
public interface AuthService {
    
    // ========== CORE AUTHENTICATION ==========
    
    /**
     * Authenticate user with email and password
     * @param loginRequest Contains email and password
     * @return LoginResponse with user details and session info
     * @throws InvalidCredentialsException if credentials are wrong
     * @throws AccountLockedException if account is locked
     * @throws UserNotFoundException if user doesn't exist
     */
    LoginResponse authenticateUser(LoginRequest loginRequest);
    
    /**
     * Logout user and invalidate session
     * @param sessionId HTTP session ID
     * @param userId User ID for audit logging
     */
    void logout(String sessionId, Long userId);
    
    /**
     * Validate if session is still active and valid
     * @param sessionId HTTP session ID
     * @return true if session is valid and not expired
     */
    boolean validateSession(String sessionId);
    
    /**
     * Get user from active session
     * @param sessionId HTTP session ID
     * @return User entity if session is valid
     * @throws InvalidSessionException if session is invalid
     */
    User getUserFromSession(String sessionId);
    
    // ========== PASSWORD MANAGEMENT ==========
    
    /**
     * Generate password reset token
     * @param email User email
     * @return Reset token string (simple UUID)
     * @throws UserNotFoundException if email not found
     */
    String generatePasswordResetToken(String email);
    
    /**
     * Verify password reset token
     * @param token Reset token
     * @return true if token is valid and not expired
     */
    boolean verifyPasswordResetToken(String token);
    
    /**
     * Reset password using token
     * @param token Reset token
     * @param newPassword New password
     * @return true if password reset successful
     * @throws InvalidTokenException if token is invalid/expired
     * @throws ValidationException if password doesn't meet requirements
     */
    boolean resetPassword(String token, String newPassword);
    
    // ========== ACCOUNT SECURITY ==========
    
    /**
     * Check if account is locked due to failed login attempts
     * @param email User email
     * @return true if account is locked
     */
    boolean isAccountLocked(String email);
    
    /**
     * Lock user account (for security reasons)
     * @param email User email
     * @param reason Reason for locking
     * @param lockedBy User who locked the account
     */
    void lockUserAccount(String email, String reason, User lockedBy);
    
    /**
     * Unlock user account
     * @param email User email
     * @param unlockedBy User who unlocked the account
     */
    void unlockUserAccount(String email, User unlockedBy);
    
    /**
     * Record failed login attempt
     * @param email User email
     * @param ipAddress IP address of failed attempt
     */
    void recordFailedLoginAttempt(String email, String ipAddress);
    
    /**
     * Reset failed login attempts count
     * @param email User email
     */
    void resetFailedLoginAttempts(String email);
    
    // ========== SESSION MANAGEMENT ==========
    
    /**
     * Create new user session
     * @param user User entity
     * @param ipAddress Client IP address
     * @return Session ID (HTTP session)
     */
    String createUserSession(User user, String ipAddress);
    
    /**
     * Extend session timeout for active user
     * @param sessionId Session ID to extend
     */
    void extendSession(String sessionId);
    
    /**
     * Invalidate specific session
     * @param sessionId Session ID to invalidate
     */
    void invalidateSession(String sessionId);
    
    /**
     * Get active sessions count for user
     * @param userId User ID
     * @return Number of active sessions
     */
    int getActiveSessionCount(Long userId);
    
    /**
     * Invalidate all sessions for user (useful when password changed)
     * @param userId User ID
     */
    void invalidateAllUserSessions(Long userId);
    
    // ========== SECURITY VALIDATION ==========
    
    /**
     * Check if user has required role
     * @param user User entity
     * @param requiredRole Required role for operation
     * @return true if user has permission
     */
    boolean hasRolePermission(User user, String requiredRole);
    
    /**
     * Check if user can perform banking action
     * @param user User entity
     * @param action Action to check (e.g., "APPROVE_LOAN", "PROCESS_TRANSACTION")
     * @return true if user has permission
     */
    boolean canPerformBankingAction(User user, String action);
    
    /**
     * Validate password strength for banking requirements
     * @param password Password to validate
     * @return true if password meets banking security standards
     */
    boolean isValidBankingPassword(String password);
    
    // ========== AUDIT AND LOGGING ==========
    
    /**
     * Log authentication event for banking compliance
     * @param user User entity
     * @param action Action performed (LOGIN, LOGOUT, FAILED_LOGIN, etc.)
     * @param ipAddress Client IP address
     * @param sessionId Session ID
     * @param details Additional details
     */
    void logAuthenticationEvent(User user, String action, String ipAddress, String sessionId, String details);
    
    /**
     * Check if session is expired
     * @param sessionId Session ID
     * @return true if session has expired
     */
    boolean isSessionExpired(String sessionId);
    
    /**
     * Get session creation time
     * @param sessionId Session ID
     * @return Session creation timestamp
     */
    java.time.LocalDateTime getSessionCreationTime(String sessionId);
}
