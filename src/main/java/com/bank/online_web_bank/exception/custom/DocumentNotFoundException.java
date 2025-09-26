package com.bank.online_web_bank.exception.custom;

/**
 * DocumentNotFoundException - Custom exception for KYC document operations
 * University Level Implementation for Sri Lankan banking system
 */
public class DocumentNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Document not found";
    
    public DocumentNotFoundException() {
        super(DEFAULT_MESSAGE);
    }
    
    public DocumentNotFoundException(String message) {
        super(message);
    }
    
    public DocumentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public DocumentNotFoundException(Long documentId) {
        super("Document not found with ID: " + documentId);
    }
    
    public DocumentNotFoundException(String documentNumber, String documentType) {
        super("Document not found: " + documentType + " with number: " + documentNumber);
    }
    
    public DocumentNotFoundException(Long userId, String documentType) {
        super("Document not found for user " + userId + " of type: " + documentType);
    }
}
