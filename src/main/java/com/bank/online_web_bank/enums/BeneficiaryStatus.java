package com.bank.online_web_bank.enums;

public enum BeneficiaryStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    PENDING_VERIFICATION("Pending Verification"),
    BLOCKED("Blocked");

    private final String displayName;

    BeneficiaryStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isActive() {
        return this == ACTIVE;
    }

    public boolean isInactive() {
        return this == INACTIVE;
    }

    public boolean isPendingVerification() {
        return this == PENDING_VERIFICATION;
    }

    public boolean isBlocked() {
        return this == BLOCKED;
    }

    public boolean allowsTransfer() {
        return this == ACTIVE;
    }

    public boolean needsVerification() {
        return this == PENDING_VERIFICATION;
    }

    public boolean canBeActivated() {
        return this == INACTIVE || this == PENDING_VERIFICATION;
    }

    public boolean canBeBlocked() {
        return this == ACTIVE || this == INACTIVE;
    }

    public boolean isOperational() {
        return this == ACTIVE;
    }
}