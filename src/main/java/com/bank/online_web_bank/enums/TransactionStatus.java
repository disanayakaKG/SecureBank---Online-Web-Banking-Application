package com.bank.online_web_bank.enums;

public enum TransactionStatus {
    PENDING("Pending"),
    PROCESSING("Processing"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    REQUIRES_APPROVAL("Requires Approval");

    private final String displayName;

    TransactionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isProcessing() {
        return this == PROCESSING;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public boolean isFailed() {
        return this == FAILED;
    }

    public boolean isCancelled() {
        return this == CANCELLED;
    }

    public boolean requiresApproval() {
        return this == REQUIRES_APPROVAL;
    }

    public boolean isFinal() {
        return this == COMPLETED || this == FAILED || this == CANCELLED;
    }

    public boolean isInProgress() {
        return this == PENDING || this == PROCESSING || this == REQUIRES_APPROVAL;
    }

    public boolean isSuccessful() {
        return this == COMPLETED;
    }

    public boolean needsProcessing() {
        return this == PENDING || this == REQUIRES_APPROVAL;
    }

    public boolean canBeCancelled() {
        return this == PENDING || this == REQUIRES_APPROVAL;
    }

    public boolean canBeApproved() {
        return this == REQUIRES_APPROVAL;
    }
}