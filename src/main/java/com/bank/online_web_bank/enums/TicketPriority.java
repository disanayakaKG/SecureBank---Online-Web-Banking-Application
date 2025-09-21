package com.bank.online_web_bank.enums;

public enum TicketPriority {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical"),
    URGENT("Urgent");

    private final String displayName;

    TicketPriority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isLow() {
        return this == LOW;
    }

    public boolean isMedium() {
        return this == MEDIUM;
    }

    public boolean isHigh() {
        return this == HIGH;
    }

    public boolean isCritical() {
        return this == CRITICAL;
    }

    public boolean isUrgent() {
        return this == URGENT;
    }

    public boolean requiresImmediateAttention() {
        return this == CRITICAL || this == URGENT;
    }

    public boolean canWaitInQueue() {
        return this == LOW || this == MEDIUM;
    }

    public int getResponseTimeHours() {
        switch (this) {
            case URGENT: return 1;
            case CRITICAL: return 4;
            case HIGH: return 8;
            case MEDIUM: return 24;
            case LOW: return 72;
            default: return 24;
        }
    }

    public int getPriorityLevel() {
        switch (this) {
            case URGENT: return 5;
            case CRITICAL: return 4;
            case HIGH: return 3;
            case MEDIUM: return 2;
            case LOW: return 1;
            default: return 2;
        }
    }
}