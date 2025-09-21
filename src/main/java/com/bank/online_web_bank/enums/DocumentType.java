package com.bank.online_web_bank.enums;

public enum DocumentType {
    NATIONAL_ID("National ID Card"),
    PASSPORT("Passport"),
    DRIVING_LICENSE("Driving License"),
    UTILITY_BILL("Utility Bill"),
    BANK_STATEMENT("Bank Statement"),
    SALARY_CERTIFICATE("Salary Certificate"),
    EMPLOYMENT_LETTER("Employment Letter"),
    BIRTH_CERTIFICATE("Birth Certificate"),
    MARRIAGE_CERTIFICATE("Marriage Certificate"),
    ADDRESS_PROOF("Address Proof"),
    INCOME_PROOF("Income Proof"),
    OTHER("Other Document");

    private final String displayName;

    DocumentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isIdentityDocument() {
        return this == NATIONAL_ID || this == PASSPORT || this == DRIVING_LICENSE;
    }

    public boolean isAddressDocument() {
        return this == UTILITY_BILL || this == BANK_STATEMENT || this == ADDRESS_PROOF;
    }

    public boolean isIncomeDocument() {
        return this == SALARY_CERTIFICATE || this == EMPLOYMENT_LETTER || this == INCOME_PROOF;
    }

    public boolean requiresExpiry() {
        return this == NATIONAL_ID || this == PASSPORT || this == DRIVING_LICENSE;
    }

    public boolean isMandatoryForKYC() {
        return this == NATIONAL_ID || this == PASSPORT;
    }

    public int getValidityMonths() {
        switch (this) {
            case NATIONAL_ID: return 120; // 10 years
            case PASSPORT: return 120; // 10 years
            case DRIVING_LICENSE: return 60; // 5 years
            case UTILITY_BILL: return 3; // 3 months
            case BANK_STATEMENT: return 3; // 3 months
            default: return 12; // 1 year
        }
    }
}