package com.bank.online_web_bank.exception.custom;

public class InvalidCredentialsException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Invalid email or password";
    
    public InvalidCredentialsException() {
        super(DEFAULT_MESSAGE);
    }
    
    public InvalidCredentialsException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public InvalidCredentialsException(String email) {
        super("Invalid credentials for user: " + email);
    }
    
    public InvalidCredentialsException(String email, int attemptCount) {
        super("Invalid credentials for user: " + email + ". Attempt " + attemptCount);
    }
}
