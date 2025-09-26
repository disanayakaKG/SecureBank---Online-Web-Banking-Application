package com.bank.online_web_bank.exception.custom;

public class LoanNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Loan not found";
    private String errorCode;
    
    public LoanNotFoundException() {
        super(DEFAULT_MESSAGE);
    }
    
    public LoanNotFoundException(String message) {
        super(message);
    }
    
    public LoanNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public LoanNotFoundException(Long loanId) {
        super("Loan not found with ID: " + loanId);
        this.errorCode = "LOAN_NOT_FOUND_BY_ID";
    }
    
    public LoanNotFoundException(String loanNumber, boolean isLoanNumber) {
        super("Loan not found with number: " + loanNumber);
        this.errorCode = "LOAN_NOT_FOUND_BY_NUMBER";
    }
    
    public LoanNotFoundException(Long customerId, String loanType) {
        super("Loan not found for customer ID: " + customerId + " with type: " + loanType);
        this.errorCode = "LOAN_NOT_FOUND_BY_CUSTOMER_TYPE";
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}