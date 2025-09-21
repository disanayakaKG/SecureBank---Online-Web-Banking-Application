package com.bank.online_web_bank.enums;

public enum ConfigStatus {
    ACTIVE("Active"),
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
        return this == DRAFT || this == REJECTED;
    }

    public boolean isEffective() {
        return this == ACTIVE;
    }

    public boolean needsApproval() {
        return this == PENDING;
    }

    public boolean isFinal() {
        return this == ACTIVE || this == ARCHIVED || this == REJECTED;
    }

    public boolean canBeActivated() {
        return this == PENDING || this == DRAFT;
    }

    public boolean canBeArchived() {
        return this == ACTIVE;
    }
}