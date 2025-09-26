package com.bank.online_web_bank.enums;

public enum DocumentStatus {
    PENDING("Pending Review"),
    SUBMITTED("Submitted for Verification"),
    VERIFIED("Verified"),
    REJECTED("Rejected"),
    RESUBMISSION_REQUIRED("Resubmission Required"),
    FLAGGED("Flagged for Review"),
    EXPIRED("Expired"),
    DELETED("Deleted");

    private final String displayName;

    DocumentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isPending() {
        return this == PENDING || this == SUBMITTED;
    }

    public boolean isVerified() {
        return this == VERIFIED;
    }

    public boolean isRejected() {
        return this == REJECTED;
    }

    public boolean needsResubmission() {
        return this == RESUBMISSION_REQUIRED;
    }

    public boolean isFlagged() {
        return this == FLAGGED;
    }

    public boolean isExpired() {
        return this == EXPIRED;
    }

    public boolean isDeleted() {
        return this == DELETED;
    }

    public boolean canBeVerified() {
        return this == PENDING || this == SUBMITTED || this == FLAGGED || this == RESUBMISSION_REQUIRED;
    }

    public boolean canBeRejected() {
        return this == PENDING || this == SUBMITTED || this == FLAGGED;
    }

    public boolean needsAction() {
        return this == PENDING || this == SUBMITTED || this == FLAGGED;
    }

    public boolean isFinal() {
        return this == VERIFIED || this == DELETED;
    }

    public boolean isActive() {
        return this != DELETED && this != EXPIRED;
    }
}