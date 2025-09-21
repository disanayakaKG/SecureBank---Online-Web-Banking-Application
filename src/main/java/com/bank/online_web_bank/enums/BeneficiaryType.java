package com.bank.online_web_bank.enums;

public enum BeneficiaryType {
    INTERNAL("Internal Bank Transfer"),
    EXTERNAL("External Bank Transfer"),
    INTERNATIONAL("International Transfer");

    private final String displayName;

    BeneficiaryType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isInternal() {
        return this == INTERNAL;
    }

    public boolean isExternal() {
        return this == EXTERNAL;
    }

    public boolean isInternational() {
        return this == INTERNATIONAL;
    }

    public boolean requiresSwiftCode() {
        return this == INTERNATIONAL;
    }

    public boolean hasTransferFee() {
        return this == EXTERNAL || this == INTERNATIONAL;
    }

    public boolean isInstantTransfer() {
        return this == INTERNAL;
    }

    public boolean requiresAdditionalVerification() {
        return this == INTERNATIONAL;
    }

    public boolean supportsSameDayTransfer() {
        return this == INTERNAL || this == EXTERNAL;
    }
}