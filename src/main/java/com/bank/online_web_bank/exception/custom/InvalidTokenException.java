package com.bank.online_web_bank.exception.custom;

public class InvalidTokenException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Invalid or expired token";
    
    public InvalidTokenException() {
        super(DEFAULT_MESSAGE);
    }
    
    public InvalidTokenException(String message) {
        super(message);
    }
    
    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public InvalidTokenException(String token, String tokenType) {
        super("Invalid " + tokenType + " token: " + token);
    }
}