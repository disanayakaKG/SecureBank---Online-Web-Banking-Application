package com.bank.online_web_bank.enums;

public enum ConfigCategory {
    BANKING("Banking Operations"),
    SECURITY("Security Settings"),
    INTEREST_RATES("Interest Rates"),
    TRANSACTION_LIMITS("Transaction Limits"),
    FEES_AND_CHARGES("Fees and Charges"),
    LOAN_POLICIES("Loan Policies"),
    SYSTEM_SETTINGS("System Settings"),
    NOTIFICATION_SETTINGS("Notification Settings"),
    COMPLIANCE("Compliance and Regulatory"),
    GENERAL("General Settings");

    private final String displayName;

    ConfigCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isBankingRelated() {
        return this == BANKING || this == INTEREST_RATES || this == TRANSACTION_LIMITS || this == LOAN_POLICIES;
    }

    public boolean isSecurityRelated() {
        return this == SECURITY || this == COMPLIANCE;
    }

    public boolean isSystemRelated() {
        return this == SYSTEM_SETTINGS || this == NOTIFICATION_SETTINGS;
    }

    public boolean isFinancialRelated() {
        return this == INTEREST_RATES || this == FEES_AND_CHARGES || this == TRANSACTION_LIMITS;
    }

    public boolean requiresManagerApproval() {
        return this == INTEREST_RATES || this == LOAN_POLICIES || this == SECURITY || this == COMPLIANCE;
    }

    public boolean isCustomerVisible() {
        return this == INTEREST_RATES || this == FEES_AND_CHARGES || this == GENERAL;
    }
}