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
 * AccountResponse - Comprehensive DTO for account responses
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountResponse {
    
    // Account identification
    private Long accountId;
    private String accountNumber;
    private AccountType accountType;
    
    // Customer information
    private Long customerId;
    private String accountHolderName;
    private Boolean isJointAccount;
    private String jointAccountHolderName;
    
    // Financial information
    private BigDecimal balance;
    private BigDecimal availableBalance;
    private BigDecimal heldAmount;
    private String currencyCode;
    
    // Account status and configuration
    private AccountStatus status;
    private BigDecimal interestRate;
    
    // Contact information
    private String contactNumber;
    private String emailAddress;
    private String preferredBranch;
    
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
    
    // Alert preferences
    private Boolean smsAlerts;
    private Boolean emailAlerts;
    private Boolean onlineAccess;
    
    // Audit information
    private String createdBy;
    
    // Helper methods for display
    public String getAccountTypeDisplayName() {
        return accountType != null ? accountType.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }
    
    public boolean isClosed() {
        return status == AccountStatus.CLOSED;
    }
    
    public boolean isSuspended() {
        return status == AccountStatus.SUSPENDED;
    }
    
    public boolean canTransact() {
        return Boolean.TRUE.equals(canTransact) && isActive();
    }
    
    public boolean hasJointHolder() {
        return Boolean.TRUE.equals(hasJointHolder);
    }
    
    public String getFormattedBalance() {
        return formatCurrency(balance);
    }
    
    public String getFormattedAvailableBalance() {
        return formatCurrency(availableBalance);
    }
    
    public String getFormattedAccountNumber() {
        if (accountNumber == null || accountNumber.length() < 12) {
            return accountNumber;
        }
        // Format: 123-4567-8901-2345
        return accountNumber.substring(0, 3) + "-" +
               accountNumber.substring(3, 7) + "-" +
               accountNumber.substring(7, 11) + "-" +
               accountNumber.substring(11);
    }
    
    public String getShortAccountNumber() {
        if (accountNumber == null) return "N/A";
        return accountNumber.length() > 8 ? 
               "***" + accountNumber.substring(accountNumber.length() - 4) : 
               accountNumber;
    }
    
    public String getAccountSummary() {
        return String.format("%s (%s) - %s", 
                           getFormattedAccountNumber(), 
                           getAccountTypeDisplayName(), 
                           getFormattedBalance());
    }
    
    public boolean hasLowBalance() {
        if (balance == null) return false;
        BigDecimal threshold = accountType == AccountType.SAVINGS ? 
                              new BigDecimal("1000") : new BigDecimal("5000");
        return balance.compareTo(threshold) < 0;
    }
    
    public boolean hasInsufficientFunds(BigDecimal amount) {
        return availableBalance == null || 
               availableBalance.compareTo(amount) < 0;
    }
    
    public String getBalanceStatus() {
        if (hasLowBalance()) return "Low Balance";
        if (balance != null && balance.compareTo(BigDecimal.ZERO) == 0) return "Zero Balance";
        return "Normal";
    }
    
    public String getAccountAge() {
        if (createdAt == null) return "Unknown";
        
        long days = java.time.Duration.between(createdAt, LocalDateTime.now()).toDays();
        if (days < 30) return days + " days";
        if (days < 365) return (days / 30) + " months";
        return (days / 365) + " years";
    }
    
    public boolean isRecentlyOpened() {
        if (createdAt == null) return false;
        return createdAt.isAfter(LocalDateTime.now().minusDays(30));
    }
    
    public boolean isLongstanding() {
        if (createdAt == null) return false;
        return createdAt.isBefore(LocalDateTime.now().minusYears(1));
    }
    
    public String getLastTransactionAge() {
        if (lastTransactionDate == null) return "No transactions";
        
        long days = java.time.Duration.between(lastTransactionDate, LocalDateTime.now()).toDays();
        if (days == 0) return "Today";
        if (days == 1) return "Yesterday";
        if (days < 7) return days + " days ago";
        if (days < 30) return (days / 7) + " weeks ago";
        return (days / 30) + " months ago";
    }
    
    public boolean isDormant() {
        if (lastTransactionDate == null) return false;
        return lastTransactionDate.isBefore(LocalDateTime.now().minusMonths(6));
    }
    
    public String getInterestRateFormatted() {
        if (interestRate == null) return "0.00%";
        return String.format("%.2f%%", interestRate.multiply(new BigDecimal("100")));
    }
    
    public boolean isSavingsAccount() {
        return accountType == AccountType.SAVINGS;
    }
    
    public boolean isCurrentAccount() {
        return accountType == AccountType.CURRENT;
    }
    
    public boolean isFixedDepositAccount() {
        return accountType == AccountType.FIXED_DEPOSIT;
    }
    
    public boolean hasAlertPreferences() {
        return Boolean.TRUE.equals(smsAlerts) || Boolean.TRUE.equals(emailAlerts);
    }
    
    public String getAlertPreferencesText() {
        if (!hasAlertPreferences()) return "No alerts enabled";
        
        StringBuilder prefs = new StringBuilder();
        if (Boolean.TRUE.equals(smsAlerts)) prefs.append("SMS");
        if (Boolean.TRUE.equals(emailAlerts)) {
            if (prefs.length() > 0) prefs.append(", ");
            prefs.append("Email");
        }
        return prefs.toString() + " alerts enabled";
    }
    
    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "LKR 0.00";
        String currency = currencyCode != null ? currencyCode : "LKR";
        return String.format("%s %,.2f", currency, amount);
    }
}