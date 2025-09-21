package com.bank.online_web_bank.exception.custom;

import java.math.BigDecimal;

public class InvalidTransactionException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Invalid transaction";
    
    public InvalidTransactionException() {
        super(DEFAULT_MESSAGE);
    }
    
    public InvalidTransactionException(String message) {
        super(message);
    }
    
    public InvalidTransactionException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public InvalidTransactionException(String transactionType, String reason) {
        super("Invalid " + transactionType + " transaction: " + reason);
    }
    
    public InvalidTransactionException(BigDecimal amount, String reason) {
        super("Invalid transaction amount " + amount + ": " + reason);
    }
    
    public InvalidTransactionException(Long fromAccountId, Long toAccountId, String reason) {
        super("Invalid transaction from account " + fromAccountId + " to account " + toAccountId + ": " + reason);
    }
}
