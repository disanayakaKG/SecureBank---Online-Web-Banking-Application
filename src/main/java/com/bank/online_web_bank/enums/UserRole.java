package com.bank.online_web_bank.enums;

public enum UserRole {
    CUSTOMER("Customer"),
    CASHIER("Cashier"),
    LOAN_MANAGER("Loan Manager"),
    BANK_MANAGER("Bank Manager"),
    CUSTOMER_SUPPORT("Customer Support"),
    IT_PERSONNEL("IT Personnel");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isStaff() {
        return this != CUSTOMER;
    }

    public boolean isCustomer() {
        return this == CUSTOMER;
    }

    public boolean canManageStaff() {
        return this == BANK_MANAGER || this == IT_PERSONNEL;
    }

    public boolean canProcessTransactions() {
        return this == CASHIER || this == BANK_MANAGER;
    }

    public boolean canManageLoans() {
        return this == LOAN_MANAGER || this == BANK_MANAGER;
    }

    public boolean canAccessReports() {
        return this == LOAN_MANAGER || this == BANK_MANAGER || this == IT_PERSONNEL;
    }

    public boolean canManageSystem() {
        return this == IT_PERSONNEL;
    }

    public boolean canProvideSupport() {
        return this == CUSTOMER_SUPPORT || this == BANK_MANAGER;
    }
}