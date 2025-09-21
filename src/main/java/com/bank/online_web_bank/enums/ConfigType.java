package com.bank.online_web_bank.enums;

public enum ConfigType {
    INTEREST_RATE("Interest Rate"),
    TRANSACTION_LIMIT("Transaction Limit"),
    FEE_STRUCTURE("Fee Structure"),
    SECURITY_SETTING("Security Setting"),
    NOTIFICATION_SETTING("Notification Setting"),
    SYSTEM_PARAMETER("System Parameter"),
    BUSINESS_RULE("Business Rule"),
    CURRENCY_SETTING("Currency Setting"),
    TIME_SETTING("Time Setting"),
    VALIDATION_RULE("Validation Rule");

    private final String displayName;

    ConfigType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isInterestRate() {
        return this == INTEREST_RATE;
    }

    public boolean isTransactionLimit() {
        return this == TRANSACTION_LIMIT;
    }

    public boolean isFeeStructure() {
        return this == FEE_STRUCTURE;
    }

    public boolean isSecuritySetting() {
        return this == SECURITY_SETTING;
    }

    public boolean isSystemParameter() {
        return this == SYSTEM_PARAMETER;
    }

    public boolean requiresNumericValue() {
        return this == INTEREST_RATE || this == TRANSACTION_LIMIT || this == FEE_STRUCTURE;
    }

    public boolean isCriticalSetting() {
        return this == SECURITY_SETTING || this == SYSTEM_PARAMETER;
    }

    public boolean affectsCustomers() {
        return this == INTEREST_RATE || this == TRANSACTION_LIMIT || this == FEE_STRUCTURE || this == NOTIFICATION_SETTING;
    }

    public boolean requiresApproval() {
        return this == INTEREST_RATE || this == FEE_STRUCTURE || this == SECURITY_SETTING;
    }
}