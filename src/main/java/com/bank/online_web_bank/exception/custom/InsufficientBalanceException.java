package com.bank.online_web_bank.exception.custom;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Insufficient balance for this transaction";
    
    public InsufficientBalanceException() {
        super(DEFAULT_MESSAGE);
    }
    
    public InsufficientBalanceException(String message) {
        super(message);
    }
    
    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public InsufficientBalanceException(BigDecimal requestedAmount, BigDecimal availableBalance) {
        super("Insufficient balance. Requested: " + requestedAmount + ", Available: " + availableBalance);
    }
    
    public InsufficientBalanceException(Long accountId, BigDecimal requestedAmount, BigDecimal availableBalance) {
        super("Insufficient balance for account " + accountId + ". Requested: " + requestedAmount + ", Available: " + availableBalance);
    }
    
    public InsufficientBalanceException(BigDecimal requestedAmount, BigDecimal availableBalance, BigDecimal minimumBalance) {
        super("Insufficient balance. Requested: " + requestedAmount + ", Available: " + availableBalance + ", Minimum required: " + minimumBalance);
    }
}
