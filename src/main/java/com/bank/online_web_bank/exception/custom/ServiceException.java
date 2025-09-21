package com.bank.online_web_bank.exception.custom;

public class ServiceException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Service operation failed";
    
    public ServiceException() {
        super(DEFAULT_MESSAGE);
    }
    
    public ServiceException(String message) {
        super(message);
    }
    
    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public ServiceException(String serviceName, String operation, String reason) {
        super(serviceName + " service " + operation + " failed: " + reason);
    }
}