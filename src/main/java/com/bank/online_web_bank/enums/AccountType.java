package com.bank.online_web_bank.enums;

import java.math.BigDecimal;

public enum AccountType {
    SAVINGS("Savings Account"),
    CURRENT("Current Account"),
    SALARY("Salary Account"),
    BUSINESS("Business Account"),
    FIXED_DEPOSIT("Fixed Deposit Account");

    private final String displayName;

    AccountType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean earnsInterest() {
        return this == SAVINGS || this == SALARY || this == FIXED_DEPOSIT;
    }

    public boolean isSavings() {
        return this == SAVINGS;
    }

    public boolean isCurrent() {
        return this == CURRENT;
    }

    public boolean isSalary() {
        return this == SALARY;
    }

    public boolean isBusiness() {
        return this == BUSINESS;
    }

    public boolean isFixedDeposit() {
        return this == FIXED_DEPOSIT;
    }

    public boolean isBusinessAccount() {
        return this == BUSINESS || this == CURRENT;
    }

    public boolean isPersonalAccount() {
        return this == SAVINGS || this == SALARY;
    }

    public boolean allowsDailyTransactions() {
        return this != FIXED_DEPOSIT;
    }

    public boolean allowsOverdraft() {
        return this == CURRENT || this == BUSINESS;
    }

    public boolean requiresMinimumBalance() {
        return true; // All account types have minimum balance
    }

    public BigDecimal getDefaultMinimumBalance() {
        switch (this) {
            case SAVINGS: return new BigDecimal("1000");
            case CURRENT: return new BigDecimal("5000");
            case SALARY: return new BigDecimal("500");
            case BUSINESS: return new BigDecimal("10000");
            case FIXED_DEPOSIT: return new BigDecimal("50000");
            default: return BigDecimal.ZERO;
        }
    }
}