package com.bank.online_web_bank.exception.custom;

import java.time.LocalDateTime;

public class AccountLockedException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Account is locked due to multiple failed login attempts";
    
    public AccountLockedException() {
        super(DEFAULT_MESSAGE);
    }
    
    public AccountLockedException(String message) {
        super(message);
    }
    
    public AccountLockedException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public AccountLockedException(String email, LocalDateTime lockUntil) {
        super("Account " + email + " is locked until " + lockUntil);
    }
    
    public AccountLockedException(String email, int failedAttempts, LocalDateTime lockUntil) {
        super("Account " + email + " is locked after " + failedAttempts + " failed attempts. Locked until " + lockUntil);
    }
    
    public AccountLockedException(String email, String reason) {
        super("Account " + email + " is locked: " + reason);
    }
}
