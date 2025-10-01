package com.bank.online_web_bank.dto.response;

import com.bank.online_web_bank.entity.CustomerSettings;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSettingsResponse {
    
    private Long settingsId;
    private Long userId;
    private String customerName;
    private String customerEmail;
    
    // Current limits
    private BigDecimal dailyTransactionLimit;
    private BigDecimal perTransactionLimit;
    private BigDecimal monthlyTransactionLimit;
    
    // Requested limits
    private BigDecimal requestedDailyLimit;
    private BigDecimal requestedPerTransactionLimit;
    private BigDecimal requestedMonthlyLimit;
    
    // Request details
    private CustomerSettings.RequestStatus requestStatus;
    private String requestReason;
    private LocalDateTime requestDate;
    
    // Approval details
    private Long approvedBy;
    private String approvedByName;
    private LocalDateTime approvalDate;
    private String approvalComments;
    
    // Preferences
    private Boolean smsNotifications;
    private Boolean emailNotifications;
    private Boolean transactionAlerts;
    
    // Security
    private Boolean twoFactorEnabled;
    private Integer autoLogoutMinutes;
    
    // Usage info
    private BigDecimal dailyUsage;
    private BigDecimal monthlyUsage;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Helper methods
    public boolean hasActiveLimitRequest() {
        return requestStatus == CustomerSettings.RequestStatus.PENDING;
    }
    
    public boolean canRequestLimitIncrease() {
        return requestStatus == null || 
               requestStatus == CustomerSettings.RequestStatus.NONE || 
               requestStatus == CustomerSettings.RequestStatus.REJECTED || 
               requestStatus == CustomerSettings.RequestStatus.EXPIRED;
    }
    
    public String getRequestStatusDisplay() {
        return requestStatus != null ? requestStatus.getDisplayName() : "No Request";
    }
}