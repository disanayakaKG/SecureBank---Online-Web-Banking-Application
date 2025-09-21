package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.BeneficiaryStatus;
import com.bank.online_web_bank.enums.BeneficiaryType;

import java.time.LocalDateTime;

/**
 * BeneficiaryResponse - Comprehensive DTO for Beneficiary entity
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BeneficiaryResponse {
    
    // Basic beneficiary information
    private Long beneficiaryId;
    private String beneficiaryName;
    private String beneficiaryAccountNumber;
    private String bankName;
    private String bankCode;
    private String branchName;
    
    // Type and status
    private BeneficiaryType beneficiaryType;
    private BeneficiaryStatus status;
    
    // Optional details
    private String nickname;
    private String email;
    private String phoneNumber;
    private String notes;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastUsedAt;
    
    // Computed fields
    private Boolean isActive;
    private Boolean canReceiveTransfer;
    private String displayName;
    private String fullBankDetails;
    
    // Helper methods for display
    public String getBeneficiaryTypeDisplayName() {
        return beneficiaryType != null ? beneficiaryType.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    public String getFormattedAccountNumber() {
        if (beneficiaryAccountNumber == null) return "N/A";
        
        // Format account number for display (e.g., 1234-5678-9012)
        if (beneficiaryAccountNumber.length() >= 12) {
            return beneficiaryAccountNumber.substring(0, 4) + "-" +
                   beneficiaryAccountNumber.substring(4, 8) + "-" +
                   beneficiaryAccountNumber.substring(8);
        }
        return beneficiaryAccountNumber;
    }
    
    public String getLastUsedDisplay() {
        if (lastUsedAt == null) return "Never used";
        
        long days = java.time.temporal.ChronoUnit.DAYS.between(
            lastUsedAt.toLocalDate(), 
            LocalDateTime.now().toLocalDate()
        );
        
        if (days == 0) return "Today";
        if (days == 1) return "Yesterday";
        if (days < 7) return days + " days ago";
        if (days < 30) return (days / 7) + " weeks ago";
        return (days / 30) + " months ago";
    }
    
    public String getStatusColor() {
        if (status == null) return "gray";
        switch (status) {
            case ACTIVE: return "green";
            case INACTIVE: return "orange";
            case PENDING_VERIFICATION: return "blue";
            case BLOCKED: return "red";
            default: return "gray";
        }
    }
    
    public String getBeneficiaryTypeIcon() {
        if (beneficiaryType == null) return "bank";
        switch (beneficiaryType) {
            case INTERNAL: return "building";
            case EXTERNAL: return "university";
            case INTERNATIONAL: return "globe";
            default: return "bank";
        }
    }
    
    public boolean hasContactInfo() {
        return (email != null && !email.trim().isEmpty()) ||
               (phoneNumber != null && !phoneNumber.trim().isEmpty());
    }
    
    public boolean isRecentlyUsed() {
        if (lastUsedAt == null) return false;
        
        long days = java.time.temporal.ChronoUnit.DAYS.between(
            lastUsedAt.toLocalDate(), 
            LocalDateTime.now().toLocalDate()
        );
        
        return days <= 30; // Used within last 30 days
    }
    
    public boolean requiresVerification() {
        return status == BeneficiaryStatus.PENDING_VERIFICATION;
    }
    
    public boolean allowsTransfer() {
        return status != null && status.allowsTransfer();
    }
}
