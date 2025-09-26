package com.bank.online_web_bank.exception.custom;

/**
 * LoanNotFoundException - Custom Exception for Loan Operations
 * University level implementation following existing exception patterns
 * Used when loan records are not found in the system
 */
public class LoanNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Loan not found";
    private String errorCode;
    
    /**
     * Default constructor
     */
    public LoanNotFoundException() {
        super(DEFAULT_MESSAGE);
    }
    
    /**
     * Constructor with custom message
     */
    public LoanNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructor with message and cause
     */
    public LoanNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructor with loan ID
     */
    public LoanNotFoundException(Long loanId) {
        super("Loan not found with ID: " + loanId);
        this.errorCode = "LOAN_NOT_FOUND_BY_ID";
    }
    
    /**
     * Constructor with loan number
     */
    public LoanNotFoundException(String loanNumber, boolean isLoanNumber) {
        super("Loan not found with number: " + loanNumber);
        this.errorCode = "LOAN_NOT_FOUND_BY_NUMBER";
    }
    
    /**
     * Constructor with customer ID and loan type
     */
    public LoanNotFoundException(Long customerId, String loanType) {
        super("Loan not found for customer ID: " + customerId + " with type: " + loanType);
        this.errorCode = "LOAN_NOT_FOUND_BY_CUSTOMER_TYPE";
    }
    
    /**
     * Get error code for API responses
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Set custom error code
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}