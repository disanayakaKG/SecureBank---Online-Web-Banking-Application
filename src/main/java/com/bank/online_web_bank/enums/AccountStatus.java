package com.bank.online_web_bank.enums;

public enum AccountStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    SUSPENDED("Suspended"),
    PENDING("Pending Verification"),
    CLOSED("Closed");

    private final String displayName;

    AccountStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canTransact() {
        return this == ACTIVE;
    }

    public boolean isActive() {
        return this == ACTIVE;
    }

    public boolean isInactive() {
        return this == INACTIVE;
    }

    public boolean isSuspended() {
        return this == SUSPENDED;
    }

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isClosed() {
        return this == CLOSED;
    }

    public boolean canBeClosed() {
        return this == INACTIVE || this == SUSPENDED;
    }

    public boolean canBeReactivated() {
        return this == INACTIVE || this == SUSPENDED;
    }

    public boolean requiresVerification() {
        return this == PENDING;
    }

    public boolean isOperational() {
        return this == ACTIVE;
    }

    public boolean isBlocked() {
        return this == SUSPENDED || this == CLOSED;
    }
}