package com.bank.online_web_bank.exception.custom;

public class InvalidSessionException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Invalid or expired session";
    
    public InvalidSessionException() {
        super(DEFAULT_MESSAGE);
    }
    
    public InvalidSessionException(String message) {
        super(message);
    }
    
    public InvalidSessionException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public InvalidSessionException(String sessionId, boolean isSessionId) {
        super("Invalid session: " + sessionId);
    }
    
    public InvalidSessionException(String sessionId, String reason) {
        super("Invalid session " + sessionId + ": " + reason);
    }
}