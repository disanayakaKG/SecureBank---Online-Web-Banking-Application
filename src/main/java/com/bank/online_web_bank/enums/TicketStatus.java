package com.bank.online_web_bank.enums;

public enum TicketStatus {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    PENDING_CUSTOMER("Pending Customer Response"),
    RESOLVED("Resolved"),
    CLOSED("Closed"),
    ESCALATED("Escalated");

    private final String displayName;

    TicketStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isOpen() {
        return this == OPEN;
    }

    public boolean isInProgress() {
        return this == IN_PROGRESS;
    }

    public boolean isPendingCustomer() {
        return this == PENDING_CUSTOMER;
    }

    public boolean isResolved() {
        return this == RESOLVED;
    }

    public boolean isClosed() {
        return this == CLOSED;
    }

    public boolean isEscalated() {
        return this == ESCALATED;
    }

    public boolean needsStaffAction() {
        return this == OPEN || this == IN_PROGRESS || this == ESCALATED;
    }

    public boolean needsCustomerAction() {
        return this == PENDING_CUSTOMER;
    }

    public boolean isFinal() {
        return this == CLOSED;
    }

    public boolean isActive() {
        return this == OPEN || this == IN_PROGRESS || this == PENDING_CUSTOMER || this == ESCALATED;
    }

    public boolean canBeReopened() {
        return this == RESOLVED || this == CLOSED;
    }

    public boolean canBeEscalated() {
        return this == OPEN || this == IN_PROGRESS;
    }

    public boolean canBeClosed() {
        return this == RESOLVED;
    }
}
