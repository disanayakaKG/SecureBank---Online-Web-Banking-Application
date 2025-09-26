package com.bank.online_web_bank.exception.custom;

/**
 * SupportTicketException - Custom exception for support ticket operations
 * University Level Implementation for Sri Lankan banking system
 */
public class SupportTicketException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Support ticket operation failed";
    
    public SupportTicketException() {
        super(DEFAULT_MESSAGE);
    }
    
    public SupportTicketException(String message) {
        super(message);
    }
    
    public SupportTicketException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public SupportTicketException(Long ticketId) {
        super("Support ticket operation failed for ID: " + ticketId);
    }
    
    public SupportTicketException(String ticketNumber, String operation) {
        super("Failed to " + operation + " support ticket: " + ticketNumber);
    }
}
