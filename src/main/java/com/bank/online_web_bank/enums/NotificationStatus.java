package com.bank.online_web_bank.enums;

public enum NotificationStatus {
    PENDING("Pending"),
    SENT("Sent"),
    DELIVERED("Delivered"),
    READ("Read"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    EXPIRED("Expired");

    private final String displayName;

    NotificationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isSent() {
        return this == SENT;
    }

    public boolean isDelivered() {
        return this == DELIVERED;
    }

    public boolean isRead() {
        return this == READ;
    }

    public boolean isFailed() {
        return this == FAILED;
    }

    public boolean isCancelled() {
        return this == CANCELLED;
    }

    public boolean isExpired() {
        return this == EXPIRED;
    }

    public boolean isSuccessful() {
        return this == DELIVERED || this == READ;
    }

    public boolean isCompleted() {
        return this == DELIVERED || this == READ || this == FAILED || this == CANCELLED || this == EXPIRED;
    }

    public boolean canRetry() {
        return this == FAILED;
    }

    public boolean canCancel() {
        return this == PENDING || this == SENT;
    }

    public boolean needsProcessing() {
        return this == PENDING;
    }
}
