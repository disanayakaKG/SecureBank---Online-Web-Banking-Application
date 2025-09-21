package com.bank.online_web_bank.enums;

import java.math.BigDecimal;

public enum LoanType {
    HOME_LOAN("Home Loan", new BigDecimal("6.5"), 360, new BigDecimal("100000")),
    PERSONAL_LOAN("Personal Loan", new BigDecimal("12.5"), 84, new BigDecimal("50000")),
    CAR_LOAN("Car Loan", new BigDecimal("8.5"), 84, new BigDecimal("75000")),
    EDUCATION_LOAN("Education Loan", new BigDecimal("7.0"), 120, new BigDecimal("25000")),
    BUSINESS_LOAN("Business Loan", new BigDecimal("10.0"), 120, new BigDecimal("200000")),
    GOLD_LOAN("Gold Loan", new BigDecimal("9.0"), 36, new BigDecimal("10000"));

    private final String displayName;
    private final BigDecimal baseInterestRate;
    private final int maxTenureMonths;
    private final BigDecimal minimumAmount;

    LoanType(String displayName, BigDecimal baseInterestRate, int maxTenureMonths, BigDecimal minimumAmount) {
        this.displayName = displayName;
        this.baseInterestRate = baseInterestRate;
        this.maxTenureMonths = maxTenureMonths;
        this.minimumAmount = minimumAmount;
    }

    public String getDisplayName() { return displayName; }
    public BigDecimal getBaseInterestRate() { return baseInterestRate; }
    public int getMaxTenureMonths() { return maxTenureMonths; }
    public BigDecimal getMinimumAmount() { return minimumAmount; }

    public boolean isSecuredLoan() {
        return this == HOME_LOAN || this == CAR_LOAN || this == GOLD_LOAN;
    }

    public boolean requiresCollateral() {
        return this == HOME_LOAN || this == BUSINESS_LOAN;
    }
}