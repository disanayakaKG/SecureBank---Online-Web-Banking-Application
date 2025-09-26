package com.bank.online_web_bank.enums;

public enum ConfigStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    PENDING("Pending Approval"),
    ARCHIVED("Archived"),
    DRAFT("Draft"),
    REJECTED("Rejected");

    private final String displayName;

    ConfigStatus(String displayName) {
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

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isArchived() {
        return this == ARCHIVED;
    }

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isRejected() {
        return this == REJECTED;
    }

    public boolean isEditable() {
        return this == DRAFT || this == PENDING;
    }

    public boolean needsApproval() {
        return this == PENDING;
    }

    public boolean canBeActivated() {
        return this == INACTIVE || this == DRAFT || this == PENDING;
    }

    public boolean canBeArchived() {
        return this == ACTIVE || this == INACTIVE;
    }
}