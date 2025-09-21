package com.bank.online_web_bank.enums;

public enum LoanStatus {
    PENDING("Pending Application"),
    UNDER_REVIEW("Under Review"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    ACTIVE("Active"),
    COMPLETED("Completed"),
    DEFAULTED("Defaulted"),
    CLOSED("Closed");

    private final String displayName;

    LoanStatus(String displayName) {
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

    public boolean isApproved() {
        return this == APPROVED;
    }

    public boolean isRejected() {
        return this == REJECTED;
    }

    public boolean isActive() {
        return this == ACTIVE;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public boolean isDefaulted() {
        return this == DEFAULTED;
    }

    public boolean isClosed() {
        return this == CLOSED;
    }

    public boolean isInApplication() {
        return this == PENDING || this == UNDER_REVIEW;
    }

    public boolean canBeApproved() {
        return this == UNDER_REVIEW;
    }

    public boolean canBeRejected() {
        return this == PENDING || this == UNDER_REVIEW;
    }

    public boolean requiresPayments() {
        return this == ACTIVE;
    }

    public boolean isFinal() {
        return this == REJECTED || this == COMPLETED || this == CLOSED;
    }

    public boolean canBeDisbursed() {
        return this == APPROVED;
    }

    public boolean allowsEMIPayment() {
        return this == ACTIVE;
    }

    public boolean needsReviewAction() {
        return this == PENDING || this == UNDER_REVIEW;
    }
    public boolean isFinalized() {
        return this == COMPLETED || this == REJECTED || this == DEFAULTED || this == CLOSED;
    }
}