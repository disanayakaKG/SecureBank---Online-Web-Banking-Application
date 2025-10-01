package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.LimitUpdateRequest;
import com.bank.online_web_bank.dto.response.CustomerSettingsResponse;
import com.bank.online_web_bank.entity.CustomerSettings;
import com.bank.online_web_bank.entity.User;

import java.util.List;

public interface CustomerSettingsService {
    
    /**
     * Get customer settings by user ID
     */
    CustomerSettingsResponse getCustomerSettings(Long userId);
    
    /**
     * Get customer settings entity by user ID
     */
    CustomerSettings getCustomerSettingsEntity(Long userId);
    
    /**
     * Request limit update (customer action)
     */
    CustomerSettingsResponse requestLimitUpdate(LimitUpdateRequest request, User customer);
    
    /**
     * Approve limit update (manager action)
     */
    CustomerSettingsResponse approveLimitUpdate(Long settingsId, User manager, String comments);
    
    /**
     * Reject limit update (manager action)
     */
    CustomerSettingsResponse rejectLimitUpdate(Long settingsId, User manager, String reason);
    
    /**
     * Get all pending limit requests for manager review
     */
    List<CustomerSettingsResponse> getPendingLimitRequests();
    
    /**
     * Get all approved limit requests for manager review
     */
    List<CustomerSettingsResponse> getApprovedRequests();
    
    /**
     * Get all rejected limit requests for manager review
     */
    List<CustomerSettingsResponse> getRejectedRequests();
    
    /**
     * Get count of pending limit requests
     */
    long getPendingRequestsCount();
    
    /**
     * Get count of approved limit requests
     */
    long getApprovedRequestsCount();
    
    /**
     * Get count of rejected limit requests  
     */
    long getRejectedRequestsCount();
    
    /**
     * Update notification preferences
     */
    CustomerSettingsResponse updateNotificationPreferences(Long userId, 
                                                          Boolean sms, 
                                                          Boolean email, 
                                                          Boolean alerts);
    
    /**
     * Update security settings
     */
    CustomerSettingsResponse updateSecuritySettings(Long userId, 
                                                   Boolean twoFactor, 
                                                   Integer autoLogoutMinutes);
    
    /**
     * Check if user can make transaction within limits
     */
    boolean canMakeTransaction(Long userId, java.math.BigDecimal amount);
    
    /**
     * Get daily transaction usage
     */
    java.math.BigDecimal getDailyTransactionUsage(Long userId);
}