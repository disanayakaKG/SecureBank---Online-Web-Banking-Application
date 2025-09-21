package com.bank.online_web_bank.enums;

public enum ConfigCategory {
    BANKING("Banking Operations"),
    SECURITY("Security Settings"),
    NOTIFICATION("Notification Settings"),
    COMPLIANCE("Compliance & Regulatory"),
    SYSTEM("Technical System Settings");

    private final String displayName;

    ConfigCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isBanking() {
        return this == BANKING;
    }

    public boolean isSecurity() {
        return this == SECURITY;
    }

    public boolean isNotification() {
        return this == NOTIFICATION;
    }

    public boolean isCompliance() {
        return this == COMPLIANCE;
    }

    public boolean isSystem() {
        return this == SYSTEM;
    }

    public boolean requiresHighPrivilege() {
        return this == SECURITY || this == COMPLIANCE || this == SYSTEM;
    }

    public boolean affectsCustomerExperience() {
        return this == BANKING || this == NOTIFICATION;
    }

    public boolean requiresSystemRestart() {
        return this == SYSTEM;
    }
}