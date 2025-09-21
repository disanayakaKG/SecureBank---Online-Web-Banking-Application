package com.bank.online_web_bank.enums;

public enum UserStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    SUSPENDED("Suspended"),
    PENDING("Pending Verification");

    private final String displayName;

    UserStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canLogin() {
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

    public boolean needsVerification() {
        return this == PENDING;
    }

    public boolean canBeActivated() {
        return this == INACTIVE || this == PENDING;
    }

    public boolean canBeSuspended() {
        return this == ACTIVE || this == INACTIVE;
    }

    public boolean isBlocked() {
        return this == SUSPENDED;
    }

    public boolean canBeDeleted() {
    return this == ACTIVE || this == INACTIVE || this == SUSPENDED;
    }
}