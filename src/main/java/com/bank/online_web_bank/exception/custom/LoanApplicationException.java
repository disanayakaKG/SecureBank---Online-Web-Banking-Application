package com.bank.online_web_bank.exception.custom;

import java.math.BigDecimal;

public class LoanApplicationException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "Loan application error";
    
    public LoanApplicationException() {
        super(DEFAULT_MESSAGE);
    }
    
    public LoanApplicationException(String message) {
        super(message);
    }
    
    public LoanApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public LoanApplicationException(String applicantId, String reason) {
        super("Loan application rejected for applicant " + applicantId + ": " + reason);
    }
    
    public LoanApplicationException(BigDecimal requestedAmount, String loanType, String reason) {
        super("Loan application for " + loanType + " of amount " + requestedAmount + " rejected: " + reason);
    }
    
    public LoanApplicationException(String applicantId, BigDecimal requestedAmount, BigDecimal maxEligibleAmount) {
        super("Loan application for applicant " + applicantId + " rejected. Requested: " + requestedAmount + ", Max eligible: " + maxEligibleAmount);
    }
    
    public LoanApplicationException(String applicantId, String loanType, String rejectionReason) {
        super("Loan application for " + loanType + " by applicant " + applicantId + " rejected: " + rejectionReason);
    }
}
