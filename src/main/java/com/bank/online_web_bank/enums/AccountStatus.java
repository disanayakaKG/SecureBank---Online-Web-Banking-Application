package com.bank.online_web_bank.enums;

public enum AccountStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    SUSPENDED("Suspended"),
    CLOSED("Closed"),
    FROZEN("Frozen");

    private final String displayName;

    AccountStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isActive() {
        return this == ACTIVE;
    }

    public boolean canTransact() {
        return this == ACTIVE;
    }

    public boolean isClosed() {
        return this == CLOSED;
    }

    public boolean isFrozen() {
        return this == FROZEN;
    }
}