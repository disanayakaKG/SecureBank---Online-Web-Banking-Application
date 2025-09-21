package com.bank.online_web_bank.enums;

public enum TicketType {
    ACCOUNT_ISSUE("Account Issue"),
    TRANSACTION_PROBLEM("Transaction Problem"),
    CARD_ISSUE("Card Issue"),
    LOAN_INQUIRY("Loan Inquiry"),
    TECHNICAL_SUPPORT("Technical Support"),
    COMPLAINT("Complaint"),
    FEEDBACK("Feedback"),
    GENERAL_INQUIRY("General Inquiry");

    private final String displayName;

    TicketType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isAccountRelated() {
        return this == ACCOUNT_ISSUE;
    }

    public boolean isTransactionRelated() {
        return this == TRANSACTION_PROBLEM;
    }

    public boolean isCardRelated() {
        return this == CARD_ISSUE;
    }

    public boolean isLoanRelated() {
        return this == LOAN_INQUIRY;
    }

    public boolean isTechnicalIssue() {
        return this == TECHNICAL_SUPPORT;
    }

    public boolean isComplaint() {
        return this == COMPLAINT;
    }

    public boolean isFeedback() {
        return this == FEEDBACK;
    }

    public boolean isGeneralInquiry() {
        return this == GENERAL_INQUIRY;
    }

    public boolean requiresUrgentAttention() {
        return this == ACCOUNT_ISSUE || this == TRANSACTION_PROBLEM || this == CARD_ISSUE;
    }

    public boolean canBeHandledByAnyStaff() {
        return this == GENERAL_INQUIRY || this == FEEDBACK;
    }

    public boolean requiresSpecialist() {
        return this == LOAN_INQUIRY || this == TECHNICAL_SUPPORT;
    }
}