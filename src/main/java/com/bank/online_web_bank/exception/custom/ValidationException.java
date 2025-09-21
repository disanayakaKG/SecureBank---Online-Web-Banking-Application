package com.bank.online_web_bank.exception.custom;

import java.util.List;
import java.util.Map;

public class ValidationException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Validation failed";
    
    public ValidationException() {
        super(DEFAULT_MESSAGE);
    }
    
    public ValidationException(String message) {
        super(message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public ValidationException(String field, String error) {
        super("Validation failed for field '" + field + "': " + error);
    }
    
    public ValidationException(Map<String, String> fieldErrors) {
        super("Validation failed: " + buildErrorMessage(fieldErrors));
    }
    
    public ValidationException(List<String> errors) {
        super("Validation failed: " + String.join(", ", errors));
    }
    
    private static String buildErrorMessage(Map<String, String> fieldErrors) {
        StringBuilder sb = new StringBuilder();
        fieldErrors.forEach((field, error) -> 
            sb.append(field).append(": ").append(error).append("; ")
        );
        return sb.toString();
    }
}
