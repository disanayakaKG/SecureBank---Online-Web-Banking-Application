package com.bank.online_web_bank.exception.custom;

/**
 * SystemConfigException - Custom exception for system configuration operations
 * University Level Implementation for Sri Lankan banking system
 */
public class SystemConfigException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "System configuration operation failed";
    
    public SystemConfigException() {
        super(DEFAULT_MESSAGE);
    }
    
    public SystemConfigException(String message) {
        super(message);
    }
    
    public SystemConfigException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public SystemConfigException(String configKey, String operation) {
        super("Failed to " + operation + " system configuration: " + configKey);
    }
    
    public SystemConfigException(String configKey, String operation, String reason) {
        super("Failed to " + operation + " system configuration " + configKey + ": " + reason);
    }
}
