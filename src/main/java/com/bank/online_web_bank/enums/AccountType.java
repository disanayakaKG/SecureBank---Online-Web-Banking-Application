package com.bank.online_web_bank.enums;

public enum AccountType {
    SAVINGS("Savings Account"),
    CURRENT("Current Account"),
    FIXED_DEPOSIT("Fixed Deposit Account");

    private final String displayName;

    AccountType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isSavings() {
        return this == SAVINGS;
    }

    public boolean isCurrent() {
        return this == CURRENT;
    }

    public boolean isFixedDeposit() {
        return this == FIXED_DEPOSIT;
    }
}