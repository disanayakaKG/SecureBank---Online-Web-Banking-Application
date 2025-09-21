package com.bank.online_web_bank.enums;

public enum ConfigStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    PENDING("Pending Approval"),
    SCHEDULED("Scheduled for Activation"),
    ARCHIVED("Archived");

    private final String displayName;

    ConfigStatus(String displayName) {
        this.displayName = displayName;
    }

    public boolean isOperational() {
        return this == ACTIVE || this == SCHEDULED;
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

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isScheduled() {
        return this == SCHEDULED;
    }

    public boolean isArchived() {
        return this == ARCHIVED;
    }

    public boolean isEffective() {
        return this == ACTIVE;
    }

    public boolean needsApproval() {
        return this == PENDING;
    }

    public boolean canBeActivated() {
        return this == INACTIVE || this == SCHEDULED;
    }

    public boolean canBeModified() {
        return this == ACTIVE || this == INACTIVE;
    }

    public boolean isHistorical() {
        return this == ARCHIVED;
    }
}