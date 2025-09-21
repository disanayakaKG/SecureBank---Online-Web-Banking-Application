package com.bank.online_web_bank.enums;

public enum TransactionType {
    DEPOSIT("Deposit"),
    WITHDRAWAL("Withdrawal"),
    TRANSFER("Transfer"),
    PAYMENT("Payment"),
    REFUND("Refund"),
    FEE("Fee"),
    INTEREST("Interest"),
    LOAN_DISBURSEMENT("Loan Disbursement"),
    LOAN_PAYMENT("Loan Payment"),
    LOAN_EMI("EMI Payment");

    private final String displayName;

    TransactionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isCredit() {
        return this == DEPOSIT || this == REFUND || this == INTEREST || this == LOAN_DISBURSEMENT;
    }

    public boolean isDebit() {
        return this == WITHDRAWAL || this == TRANSFER || this == PAYMENT || this == FEE || 
               this == LOAN_PAYMENT || this == LOAN_EMI;
    }

    public boolean isTransfer() {
        return this == TRANSFER;
    }

    public boolean isPayment() {
        return this == PAYMENT;
    }

    public boolean isLoanRelated() {
        return this == LOAN_DISBURSEMENT || this == LOAN_PAYMENT || this == LOAN_EMI;
    }

    public boolean requiresApproval() {
        return this == TRANSFER || this == LOAN_DISBURSEMENT;
    }

    public boolean affectsBalance() {
        return true; // All transaction types affect balance
    }

    public boolean isSystemGenerated() {
        return this == INTEREST || this == FEE;
    }

    public boolean isCustomerInitiated() {
        return this == DEPOSIT || this == WITHDRAWAL || this == TRANSFER || this == PAYMENT;
    }
}