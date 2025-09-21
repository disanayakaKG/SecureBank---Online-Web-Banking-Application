package com.bank.online_web_bank.enums;

public enum DocumentStatus {
    PENDING("Pending Review"),
    UNDER_REVIEW("Under Review"),
    VERIFIED("Verified"),
    REJECTED("Rejected"),
    EXPIRED("Expired"),
    RESUBMITTED("Resubmitted");

    private final String displayName;

    DocumentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isUnderReview() {
        return this == UNDER_REVIEW;
    }

    public boolean isVerified() {
        return this == VERIFIED;
    }

    public boolean isRejected() {
        return this == REJECTED;
    }

    public boolean isExpired() {
        return this == EXPIRED;
    }

    public boolean isResubmitted() {
        return this == RESUBMITTED;
    }

    public boolean isApproved() {
        return this == VERIFIED;
    }

    public boolean needsAction() {
        return this == PENDING || this == UNDER_REVIEW || this == RESUBMITTED;
    }

    public boolean isFinal() {
        return this == VERIFIED || this == EXPIRED;
    }

    public boolean canBeReviewed() {
        return this == PENDING || this == RESUBMITTED;
    }

    public boolean canBeRejected() {
        return this == PENDING || this == UNDER_REVIEW || this == RESUBMITTED;
    }

    public boolean canBeApproved() {
        return this == PENDING || this == UNDER_REVIEW || this == RESUBMITTED;
    }
}