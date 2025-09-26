package com.bank.online_web_bank.enums;

public enum DocumentType {
    NIC("National Identity Card"),
    PASSPORT("Passport"),
    DRIVING_LICENSE("Driving License"),
    PROOF_OF_ADDRESS("Proof of Address"),
    BANK_STATEMENT("Bank Statement"),
    SALARY_CERTIFICATE("Salary Certificate"),
    EMPLOYMENT_LETTER("Employment Letter"),
    BUSINESS_REGISTRATION("Business Registration"),
    TAX_RETURN("Tax Return"),
    PROFILE_PHOTO("Profile Photo"),
    SIGNATURE("Signature"),
    OTHER("Other Document");

    private final String displayName;

    DocumentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isIdentityDocument() {
        return this == NIC || this == PASSPORT || this == DRIVING_LICENSE;
    }

    public boolean isAddressProof() {
        return this == PROOF_OF_ADDRESS || this == BANK_STATEMENT;
    }

    public boolean isIncomeProof() {
        return this == SALARY_CERTIFICATE || this == EMPLOYMENT_LETTER || this == TAX_RETURN;
    }

    public boolean isBusinessDocument() {
        return this == BUSINESS_REGISTRATION || this == TAX_RETURN;
    }

    public boolean isPhotoDocument() {
        return this == PROFILE_PHOTO;
    }

    public boolean requiresExpiry() {
        return this == NIC || this == PASSPORT || this == DRIVING_LICENSE;
    }

    public boolean isRequired() {
        return this == NIC || this == PROOF_OF_ADDRESS || this == PROFILE_PHOTO;
    }
}