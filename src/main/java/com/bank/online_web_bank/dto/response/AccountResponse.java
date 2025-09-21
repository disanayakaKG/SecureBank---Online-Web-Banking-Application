package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AccountResponse - DTO for Account entity responses
 * University Level Implementation following existing DTO patterns
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountResponse {
    
    // Basic account information
    private Long accountId;
    private String accountNumber;
    private AccountType accountType;
    private String accountTypeDisplayName;
    private Long customerId;
    
    // Account holder information
    private String accountHolderName;
    private Boolean isJointAccount;
    private String jointAccountHolderName;
    
    // Balance information
    private BigDecimal balance;
    private BigDecimal availableBalance;
    private BigDecimal heldAmount;
    private String currencyCode;
    
    // Account status and settings
    private AccountStatus status;
    private String statusDisplayName;
    private BigDecimal interestRate;
    private String branchCode;
    
    // Contact information
    private String contactNumber;
    private String emailAddress;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastTransactionDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastInterestDate;
    
    // Computed fields
    private Boolean isActive;
    private Boolean canTransact;
    private Boolean hasJointHolder;
    
    // Additional information
    private Long createdBy;
    private String createdByName;
    
    // Helper methods for display
    public String getDisplayAccountNumber() {
        if (accountNumber == null) return "N/A";
        // Format: XXX-XXXX-XXXX-XXXX
        if (accountNumber.length() >= 12) {
            return accountNumber.substring(0, 3) + "-" +
                   accountNumber.substring(3, 7) + "-" +
                   accountNumber.substring(7, 11) + "-" +
                   accountNumber.substring(11);
        }
        return accountNumber;
    }
    
    public String getFormattedBalance() {
        if (balance == null) return "0.00";
        return String.format("%,.2f %s", balance, currencyCode != null ? currencyCode : "LKR");
    }
    
    public String getFormattedAvailableBalance() {
        if (availableBalance == null) return "0.00";
        return String.format("%,.2f %s", availableBalance, currencyCode != null ? currencyCode : "LKR");
    }
    
    public String getFormattedHeldAmount() {
        if (heldAmount == null || heldAmount.compareTo(BigDecimal.ZERO) == 0) return "0.00";
        return String.format("%,.2f %s", heldAmount, currencyCode != null ? currencyCode : "LKR");
    }
    
    public String getAccountTypeDisplayName() {
        if (accountType == null) return "Unknown";
        return accountType.getDisplayName();
    }
    
    public String getStatusDisplayName() {
        if (status == null) return "Unknown";
        return status.getDisplayName();
    }
    
    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }
    
    public boolean canTransact() {
        return isActive() && availableBalance != null && availableBalance.compareTo(BigDecimal.ZERO) >= 0;
    }
    
    public boolean hasJointHolder() {
        return isJointAccount != null && isJointAccount && 
               jointAccountHolderName != null && !jointAccountHolderName.trim().isEmpty();
    }
    
    public boolean hasSufficientBalance(BigDecimal amount) {
        if (availableBalance == null || amount == null) return false;
        return availableBalance.compareTo(amount) >= 0;
    }
    
    public String getFormattedInterestRate() {
        if (interestRate == null) return "0.00%";
        return String.format("%.2f%%", interestRate.multiply(new BigDecimal("100")));
    }
    
    public String getFormattedContactNumber() {
        if (contactNumber == null || contactNumber.trim().isEmpty()) return "Not provided";
        return contactNumber.startsWith("+94") ? contactNumber : "+94" + contactNumber;
    }
    
    public String getAccountSummary() {
        return String.format("%s (%s) - %s", 
               getDisplayAccountNumber(), 
               getAccountTypeDisplayName(), 
               getFormattedBalance());
    }
    
    public String getFullAccountHolderName() {
        if (hasJointHolder()) {
            return accountHolderName + " & " + jointAccountHolderName;
        }
        return accountHolderName;
    }
    
    public boolean hasContactInfo() {
        return (contactNumber != null && !contactNumber.trim().isEmpty()) ||
               (emailAddress != null && !emailAddress.trim().isEmpty());
    }
    
    public int getDaysSinceLastTransaction() {
        if (lastTransactionDate == null) return -1;
        return (int) java.time.Duration.between(lastTransactionDate, LocalDateTime.now()).toDays();
    }
    
    public boolean isRecentlyCreated() {
        if (createdAt == null) return false;
        return java.time.Duration.between(createdAt, LocalDateTime.now()).toDays() <= 7;
    }
}