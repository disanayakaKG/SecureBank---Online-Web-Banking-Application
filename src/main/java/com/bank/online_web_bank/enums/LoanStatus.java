package com.bank.online_web_bank.enums;

public enum LoanStatus {
    PENDING("Pending Application"),
    UNDER_REVIEW("Under Review"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    ACTIVE("Active"),
    COMPLETED("Completed"),
    DEFAULTED("Defaulted"),
    CLOSED("Closed"), 
    ON_HOLD("On Hold"),
    CANCELLED("Cancelled");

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

    public boolean isCancelled() {
        return this == CANCELLED;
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
        return this == REJECTED || this == COMPLETED || this == CLOSED || this == CANCELLED;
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
        return this == COMPLETED || this == REJECTED || this == DEFAULTED || this == CLOSED || this == CANCELLED;
    }
    public boolean canBeClosed() {
        return this == ACTIVE || this == DEFAULTED;
    }
    public boolean canBePutOnHold() {
        return this == ACTIVE;
    }
    public boolean canBeReactivated() {
        return this == ON_HOLD;
    }
    public boolean isOnHold() {
        return this == ON_HOLD;
    }
    public boolean canBeDefaulted() {
        return this == ACTIVE;
    }
    public boolean canBeCompleted() {
        return this == ACTIVE;
    }
    public boolean canBeReviewed() {
        return this == PENDING || this == UNDER_REVIEW || this == ON_HOLD;
    }
    public boolean isInProgress() {
        return this == UNDER_REVIEW || this == APPROVED || this == ACTIVE || this == ON_HOLD;
    }
    public boolean isInactive() {
        return this == REJECTED || this == COMPLETED || this == DEFAULTED || this == CLOSED || this == CANCELLED;
    }
    public boolean canBeCancelled() {
        return this == PENDING || this == UNDER_REVIEW;
    }
    public boolean isCancellable() {
        return this == PENDING || this == UNDER_REVIEW;
    }
    public boolean canBeModified() {
        return this == PENDING || this == UNDER_REVIEW || this == ON_HOLD;
    }
    public boolean isModifiable() {
        return this == PENDING || this == UNDER_REVIEW || this == ON_HOLD;
    }
    public boolean canBeReviewedAgain() {
        return this == REJECTED || this == COMPLETED || this == CLOSED;
    }
}