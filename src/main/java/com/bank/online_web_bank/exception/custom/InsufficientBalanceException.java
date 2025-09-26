package com.bank.online_web_bank.exception.custom;

import java.math.BigDecimal;

/**
 * InsufficientBalanceException - Custom exception for insufficient balance scenarios
 * University Level Implementation for Sri Lankan banking system
 */
public class InsufficientBalanceException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Insufficient balance for this transaction";
    
    private final BigDecimal requestedAmount;
    private final BigDecimal availableBalance;
    
    public InsufficientBalanceException() {
        super(DEFAULT_MESSAGE);
        this.requestedAmount = null;
        this.availableBalance = null;
    }
    
    public InsufficientBalanceException(String message) {
        super(message);
        this.requestedAmount = null;
        this.availableBalance = null;
    }
    
    public InsufficientBalanceException(BigDecimal requestedAmount, BigDecimal availableBalance) {
        super(String.format("Insufficient balance. Requested: LKR %,.2f, Available: LKR %,.2f", 
                           requestedAmount, availableBalance));
        this.requestedAmount = requestedAmount;
        this.availableBalance = availableBalance;
    }
    
    public InsufficientBalanceException(String message, BigDecimal requestedAmount, BigDecimal availableBalance) {
        super(message);
        this.requestedAmount = requestedAmount;
        this.availableBalance = availableBalance;
    }
    
    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
        this.requestedAmount = null;
        this.availableBalance = null;
    }
    
    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }
    
    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }
    
    public BigDecimal getShortfall() {
        if (requestedAmount != null && availableBalance != null) {
            return requestedAmount.subtract(availableBalance);
        }
        return null;
    }
}
