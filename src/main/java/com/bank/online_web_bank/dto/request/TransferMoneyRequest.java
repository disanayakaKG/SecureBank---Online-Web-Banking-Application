package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * TransferMoneyRequest - DTO for money transfer operations
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferMoneyRequest {
    
    @NotNull(message = "Source account ID is required")
    private Long fromAccountId;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.00", message = "Transfer amount must be at least LKR 1.00")
    @DecimalMax(value = "1000000.00", message = "Transfer amount cannot exceed LKR 1,000,000.00")
    @Digits(integer = 10, fraction = 2, message = "Invalid amount format")
    private BigDecimal amount;
    
    // For internal transfers (within same bank)
    private Long toAccountId;
    
    // For external transfers (to other banks)
    private Long beneficiaryId;
    
    @Size(max = 30, message = "External account number cannot exceed 30 characters")
    private String externalAccountNumber;
    
    @Size(max = 100, message = "External bank name cannot exceed 100 characters")
    private String externalBankName;
    
    @Size(max = 100, message = "Beneficiary name cannot exceed 100 characters")
    private String beneficiaryName;
    
    // Transaction details
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    @Size(max = 50, message = "Reference cannot exceed 50 characters")
    private String reference;
    
    // Transfer type and preferences
    @Builder.Default
    private String transferType = "INTERNAL"; // INTERNAL, EXTERNAL, INTERNATIONAL
    
    @Builder.Default
    private String priority = "NORMAL"; // NORMAL, HIGH, URGENT
    
    @Builder.Default
    private Boolean saveAsBeneficiary = false;
    
    @Size(max = 50, message = "Beneficiary nickname cannot exceed 50 characters")
    private String beneficiaryNickname;
    
    // Security and verification
    @Size(max = 10, message = "OTP cannot exceed 10 characters")
    private String otp;
    
    @Builder.Default
    private Boolean requiresApproval = false;
    
    // Validation helper methods
    public boolean isInternalTransfer() {
        return toAccountId != null && toAccountId > 0;
    }
    
    public boolean isExternalTransfer() {
        return (beneficiaryId != null && beneficiaryId > 0) || 
               (externalAccountNumber != null && !externalAccountNumber.trim().isEmpty());
    }
    
    public boolean isBeneficiaryTransfer() {
        return beneficiaryId != null && beneficiaryId > 0;
    }
    
    public boolean isNewBeneficiaryTransfer() {
        return externalAccountNumber != null && !externalAccountNumber.trim().isEmpty() &&
               externalBankName != null && !externalBankName.trim().isEmpty();
    }
    
    public boolean hasValidDestination() {
        return isInternalTransfer() || isExternalTransfer();
    }
    
    public boolean shouldSaveBeneficiary() {
        return Boolean.TRUE.equals(saveAsBeneficiary) && isNewBeneficiaryTransfer();
    }
    
    public boolean isHighValueTransfer() {
        return amount != null && amount.compareTo(new BigDecimal("100000")) > 0; // Above LKR 100,000
    }
    
    public boolean isUrgentTransfer() {
        return "URGENT".equalsIgnoreCase(priority) || "HIGH".equalsIgnoreCase(priority);
    }
    
    public boolean needsOTPVerification() {
        return isHighValueTransfer() || isExternalTransfer() || isUrgentTransfer();
    }
    
    public boolean hasValidOTP() {
        return otp != null && otp.matches("\\d{6}"); // 6-digit OTP
    }
    
    public boolean hasDescription() {
        return description != null && !description.trim().isEmpty();
    }
    
    public boolean hasReference() {
        return reference != null && !reference.trim().isEmpty();
    }
    
    public String getTransferDestination() {
        if (isInternalTransfer()) {
            return "Internal Account: " + toAccountId;
        } else if (isBeneficiaryTransfer()) {
            return "Beneficiary ID: " + beneficiaryId;
        } else if (isNewBeneficiaryTransfer()) {
            return externalBankName + " - " + externalAccountNumber;
        }
        return "Unknown";
    }
    
    public String getFormattedAmount() {
        return amount != null ? String.format("LKR %,.2f", amount) : "LKR 0.00";
    }
    
    public boolean requiresManagerApproval() {
        return isHighValueTransfer() || 
               (isExternalTransfer() && amount.compareTo(new BigDecimal("50000")) > 0);
    }
    
    public boolean isValidForSriLankanBanking() {
        // Sri Lankan specific validation
        if (externalAccountNumber != null) {
            // Account number should be numeric and 10-20 digits
            return externalAccountNumber.matches("\\d{10,20}");
        }
        return true;
    }
    
    public String getTransferTypeDisplayName() {
        switch (transferType.toUpperCase()) {
            case "INTERNAL": return "Internal Transfer";
            case "EXTERNAL": return "External Bank Transfer";
            case "INTERNATIONAL": return "International Transfer";
            default: return "Transfer";
        }
    }
    
    public String getPriorityDisplayName() {
        switch (priority.toUpperCase()) {
            case "URGENT": return "Urgent";
            case "HIGH": return "High Priority";
            case "NORMAL": return "Normal";
            default: return "Standard";
        }
    }
    
    public BigDecimal getEstimatedFee() {
        if (isInternalTransfer()) {
            return BigDecimal.ZERO; // No fee for internal transfers
        } else if (isExternalTransfer()) {
            return new BigDecimal("25.00"); // LKR 25 for external transfers
        }
        return BigDecimal.ZERO;
    }
    
    public String getExpectedProcessingTime() {
        if (isInternalTransfer()) {
            return "Instant";
        } else if (isUrgentTransfer()) {
            return "Within 2 hours";
        } else if (isExternalTransfer()) {
            return "Same day";
        }
        return "1-2 business days";
    }
}
