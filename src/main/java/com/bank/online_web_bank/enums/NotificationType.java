package com.bank.online_web_bank.enums;

public enum NotificationType {
    TRANSACTION("Transaction"),
    ACCOUNT("Account"),
    LOAN("Loan"),
    SECURITY("Security"),
    KYC("KYC"),
    SUPPORT("Support"),
    PROMOTIONAL("Promotional"),
    SYSTEM("System"),
    SUMMARY("Summary"),
    MAINTENANCE("Maintenance"),
    PUSH("Push");

    private final String displayName;

    NotificationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isTransactionRelated() {
        return this == TRANSACTION;
    }

    public boolean isAccountRelated() {
        return this == ACCOUNT;
    }

    public boolean isSecurityRelated() {
        return this == SECURITY;
    }

    public boolean isPromotional() {
        return this == PROMOTIONAL;
    }

    public boolean isSystemMessage() {
        return this == SYSTEM || this == MAINTENANCE;
    }

    public boolean requiresImmediate() {
        return this == SECURITY || this == SYSTEM;
    }

    public boolean canBeBatched() {
        return this == PROMOTIONAL || this == SUMMARY;
    }

    public int getDefaultPriority() {
        switch (this) {
            case SECURITY: return 10;
            case SYSTEM: return 9;
            case TRANSACTION: return 8;
            case ACCOUNT: return 7;
            case LOAN: return 6;
            case KYC: return 5;
            case SUPPORT: return 4;
            case SUMMARY: return 3;
            case MAINTENANCE: return 2;
            case PROMOTIONAL: return 1;
            default: return 5;
        }
    }
}
