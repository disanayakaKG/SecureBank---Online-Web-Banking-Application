package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.TransactionStatus;
import com.bank.online_web_bank.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * TransactionResponse - Comprehensive DTO for Transaction entity
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionResponse {
    
    // Basic transaction information - matches Transaction entity
    private Long transactionId;
    private String transactionReference;
    private TransactionType transactionType;
    private TransactionStatus status;
    
    // Account information
    private Long fromAccountId;
    private String fromAccountNumber;
    private Long toAccountId;
    private String toAccountNumber;
    
    // Financial details
    private BigDecimal amount;
    private BigDecimal transactionFee;
    private BigDecimal serviceCharge;
    private BigDecimal totalAmount;
    
    // Transaction details
    private String description;
    private String remarks;
    
    // Balance information
    private BigDecimal fromAccountBalance;
    private BigDecimal toAccountBalance;
    
    // External transfer details
    private String beneficiaryAccount;
    private String beneficiaryName;
    private String beneficiaryBank;
    private String externalReference;
    
    // Processing information
    private Long initiatedById;
    private String initiatedByName;
    private Long processedById;
    private String processedByName;
    private Long approvedById;
    private String approvedByName;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime processedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    // Channel and security information
    private String transactionChannel;
    private String deviceInfo;
    private String ipAddress;
    private String locationInfo;
    
    // Reversal information
    private Boolean isReversal;
    private Long originalTransactionId;
    private String originalTransactionReference;
    private String reversalReason;
    
    // Helper methods for display formatting
    public String getFormattedAmount() {
        return amount != null ? "LKR " + String.format("%,.2f", amount) : "LKR 0.00";
    }
    
    public String getFormattedTotalAmount() {
        return totalAmount != null ? "LKR " + String.format("%,.2f", totalAmount) : "LKR 0.00";
    }
    
    public String getFormattedTransactionFee() {
        if (transactionFee == null || transactionFee.equals(BigDecimal.ZERO)) {
            return "No fee";
        }
        return "LKR " + String.format("%,.2f", transactionFee);
    }
    
    public String getFormattedServiceCharge() {
        if (serviceCharge == null || serviceCharge.equals(BigDecimal.ZERO)) {
            return "No charge";
        }
        return "LKR " + String.format("%,.2f", serviceCharge);
    }
    
    public String getFormattedFromAccountBalance() {
        return fromAccountBalance != null ? "LKR " + String.format("%,.2f", fromAccountBalance) : "N/A";
    }
    
    public String getFormattedToAccountBalance() {
        return toAccountBalance != null ? "LKR " + String.format("%,.2f", toAccountBalance) : "N/A";
    }
    
    public String getTransactionTypeDisplayName() {
        return transactionType != null ? transactionType.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    // Business logic methods
    public boolean isPending() {
        return TransactionStatus.PENDING.equals(status);
    }
    
    public boolean isCompleted() {
        return TransactionStatus.COMPLETED.equals(status);
    }
    
    public boolean isFailed() {
        return TransactionStatus.FAILED.equals(status);
    }
    
    public boolean isCancelled() {
        return TransactionStatus.CANCELLED.equals(status);
    }
    
    public boolean isProcessing() {
        return TransactionStatus.PROCESSING.equals(status);
    }
    
    public boolean requiresApproval() {
        return TransactionStatus.REQUIRES_APPROVAL.equals(status);
    }
    
    public boolean isExternalTransfer() {
        return beneficiaryAccount != null && beneficiaryBank != null;
    }
    
    public boolean isInternalTransfer() {
        return fromAccountNumber != null && toAccountNumber != null && !isExternalTransfer();
    }
    
    public boolean isReversal() {
        return Boolean.TRUE.equals(this.isReversal);
    }
    
    public boolean hasCharges() {
        return (transactionFee != null && transactionFee.compareTo(BigDecimal.ZERO) > 0) ||
               (serviceCharge != null && serviceCharge.compareTo(BigDecimal.ZERO) > 0);
    }
    
    // Time-based calculations
    public long getAgeInMinutes() {
        if (createdAt == null) return 0;
        return java.time.Duration.between(createdAt, LocalDateTime.now()).toMinutes();
    }
    
    public long getProcessingTimeMinutes() {
        if (createdAt == null || processedAt == null) return -1;
        return java.time.Duration.between(createdAt, processedAt).toMinutes();
    }
    
    public String getFormattedAge() {
        long minutes = getAgeInMinutes();
        if (minutes < 60) {
            return minutes + " minutes ago";
        } else if (minutes < 1440) {
            return (minutes / 60) + " hours ago";
        } else {
            return (minutes / 1440) + " days ago";
        }
    }
    
    // Transaction summary for display
    public String getTransactionSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append(getTransactionTypeDisplayName()).append(" - ");
        summary.append(getFormattedAmount());
        
        if (isExternalTransfer()) {
            summary.append(" to ").append(beneficiaryName);
            if (beneficiaryBank != null) {
                summary.append(" (").append(beneficiaryBank).append(")");
            }
        } else if (isInternalTransfer()) {
            summary.append(" to ").append(toAccountNumber);
        }
        
        return summary.toString();
    }
    
    // Account display helpers
    public String getFromAccountDisplay() {
        return fromAccountNumber != null ? fromAccountNumber : "N/A";
    }
    
    public String getToAccountDisplay() {
        if (isExternalTransfer()) {
            return beneficiaryAccount + " (" + beneficiaryBank + ")";
        }
        return toAccountNumber != null ? toAccountNumber : "N/A";
    }
    
    public String getBeneficiaryDisplay() {
        if (isExternalTransfer()) {
            return beneficiaryName + " - " + beneficiaryAccount;
        }
        return toAccountNumber != null ? "Internal Transfer - " + toAccountNumber : "N/A";
    }
    
    // Status color for UI (useful for frontend)
    public String getStatusColor() {
        if (status == null) return "gray";
        switch (status) {
            case PENDING: return "orange";
            case PROCESSING: return "blue";
            case COMPLETED: return "green";
            case FAILED: return "red";
            case CANCELLED: return "gray";
            case REQUIRES_APPROVAL: return "purple";
            default: return "gray";
        }
    }
    
    // Priority level for sorting/display
    public int getDisplayPriority() {
        if (status == null) return 0;
        switch (status) {
            case REQUIRES_APPROVAL: return 5;
            case PENDING: return 4;
            case PROCESSING: return 3;
            case COMPLETED: return 2;
            case FAILED: return 1;
            case CANCELLED: return 1;
            default: return 0;
        }
    }
    
    // Channel display
    public String getChannelDisplayName() {
        if (transactionChannel == null) return "Unknown";
        switch (transactionChannel.toUpperCase()) {
            case "ONLINE": return "Online Banking";
            case "MOBILE": return "Mobile App";
            case "ATM": return "ATM";
            case "BRANCH": return "Branch";
            case "API": return "API";
            default: return transactionChannel;
        }
    }
    
    // Description with fallback
    public String getDisplayDescription() {
        if (description != null && !description.trim().isEmpty()) {
            return description;
        }
        return getTransactionTypeDisplayName();
    }
    
    // Reference for customer display
    public String getCustomerReference() {
        return transactionReference != null ? transactionReference : 
               (externalReference != null ? externalReference : "N/A");
    }

    public static TransactionResponseBuilder builder() {
        return new TransactionResponseBuilder();
    }
}