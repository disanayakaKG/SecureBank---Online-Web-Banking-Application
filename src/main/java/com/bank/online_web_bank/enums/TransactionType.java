package com.bank.online_web_bank.enums;

public enum TransactionType {
    DEPOSIT("Deposit"),
    WITHDRAWAL("Withdrawal"),
    TRANSFER("Fund Transfer"),
    OWN_ACCOUNT_TRANSFER("Own Account Transfer"),
    BENEFICIARY_TRANSFER("Beneficiary Transfer"),
    DIRECT_TRANSFER("Direct Transfer"),
    INTERNAL_TRANSFER("Internal Transfer"),
    EXTERNAL_TRANSFER("External Transfer"),
    INTERNATIONAL_TRANSFER("International Transfer"),
    PAYMENT("Payment"),
    BILL_PAYMENT("Bill Payment"),
    UTILITY_PAYMENT("Utility Payment"),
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
        return this == WITHDRAWAL || this == TRANSFER || this == OWN_ACCOUNT_TRANSFER || 
               this == BENEFICIARY_TRANSFER || this == DIRECT_TRANSFER || this == INTERNAL_TRANSFER || 
               this == EXTERNAL_TRANSFER || this == INTERNATIONAL_TRANSFER || this == PAYMENT || 
               this == BILL_PAYMENT || this == UTILITY_PAYMENT || this == FEE || 
               this == LOAN_PAYMENT || this == LOAN_EMI;
    }

    public boolean isTransfer() {
        return this == TRANSFER || this == OWN_ACCOUNT_TRANSFER || this == BENEFICIARY_TRANSFER || 
               this == DIRECT_TRANSFER || this == INTERNAL_TRANSFER || this == EXTERNAL_TRANSFER || 
               this == INTERNATIONAL_TRANSFER;
    }

    public boolean isPayment() {
        return this == PAYMENT || this == BILL_PAYMENT || this == UTILITY_PAYMENT;
    }

    public boolean isLoanRelated() {
        return this == LOAN_DISBURSEMENT || this == LOAN_PAYMENT || this == LOAN_EMI;
    }

    public boolean requiresApproval() {
        return this == TRANSFER || this == BENEFICIARY_TRANSFER || this == DIRECT_TRANSFER || 
               this == EXTERNAL_TRANSFER || this == INTERNATIONAL_TRANSFER || this == LOAN_DISBURSEMENT;
    }

    public boolean affectsBalance() {
        return true; // All transaction types affect balance
    }

    public boolean isSystemGenerated() {
        return this == INTEREST || this == FEE;
    }

    public boolean isCustomerInitiated() {
        return this == DEPOSIT || this == WITHDRAWAL || this == TRANSFER || this == OWN_ACCOUNT_TRANSFER || 
               this == BENEFICIARY_TRANSFER || this == DIRECT_TRANSFER || this == INTERNAL_TRANSFER || 
               this == EXTERNAL_TRANSFER || this == INTERNATIONAL_TRANSFER || this == PAYMENT || 
               this == BILL_PAYMENT || this == UTILITY_PAYMENT;
    }
}