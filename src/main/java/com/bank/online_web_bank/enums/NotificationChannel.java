package com.bank.online_web_bank.enums;

public enum NotificationChannel {
    EMAIL("Email"),
    SMS("SMS"),
    PUSH("Push Notification"),
    IN_APP("In-App"),
    PHONE("Phone Call"),
    POSTAL("Postal Mail");

    private final String displayName;

    NotificationChannel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isElectronic() {
        return this == EMAIL || this == SMS || this == PUSH || this == IN_APP;
    }

    public boolean isInstant() {
        return this == SMS || this == PUSH || this == IN_APP;
    }

    public boolean requiresInternet() {
        return this == EMAIL || this == PUSH || this == IN_APP;
    }

    public boolean isPhysical() {
        return this == POSTAL || this == PHONE;
    }

    public boolean supportsBulk() {
        return this == EMAIL || this == SMS;
    }

    public boolean supportsRichContent() {
        return this == EMAIL || this == IN_APP || this == PUSH;
    }

    public boolean hasDeliveryConfirmation() {
        return this == SMS || this == EMAIL;
    }

    public int getTypicalDeliveryTimeMinutes() {
        switch (this) {
            case IN_APP: return 0;
            case PUSH: return 1;
            case SMS: return 2;
            case EMAIL: return 5;
            case PHONE: return 0;
            case POSTAL: return 24 * 60; // 1 day
            default: return 5;
        }
    }
}
