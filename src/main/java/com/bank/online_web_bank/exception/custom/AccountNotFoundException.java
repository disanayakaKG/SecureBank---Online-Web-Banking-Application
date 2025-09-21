package com.bank.online_web_bank.exception.custom;

public class AccountNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Account not found";
    private String errorCode;
    
    public AccountNotFoundException() {
        super(DEFAULT_MESSAGE);
    }
    
    public AccountNotFoundException(String message) {
        super(message);
    }
    
    public AccountNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public AccountNotFoundException(Long accountId) {
        super("Account not found with ID: " + accountId);
        this.errorCode = "ACCOUNT_NOT_FOUND_BY_ID";
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public AccountNotFoundException(String accountNumber, String accountType) {
        super("Account not found with number: " + accountNumber + " and type: " + accountType);
    }
    
}
