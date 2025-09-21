package com.bank.online_web_bank.exception.custom;

public class UserNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "User not found";
    
    public UserNotFoundException() {
        super(DEFAULT_MESSAGE);
    }
    
    public UserNotFoundException(String message) {
        super(message);
    }
    
    public UserNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public UserNotFoundException(Long userId) {
        super("User not found with ID: " + userId);
    }
    
    public UserNotFoundException(String identifier, String identifierType) {
        super("User not found with " + identifierType + ": " + identifier);
    }
}
