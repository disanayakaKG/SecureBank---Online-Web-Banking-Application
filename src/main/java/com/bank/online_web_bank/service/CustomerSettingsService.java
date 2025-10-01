package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.LimitUpdateRequest;
import com.bank.online_web_bank.dto.response.CustomerSettingsResponse;
import com.bank.online_web_bank.entity.CustomerSettings;
import com.bank.online_web_bank.entity.User;

import java.util.List;

public interface CustomerSettingsService {
    
    CustomerSettingsResponse getCustomerSettings(Long userId);
    
    CustomerSettings getCustomerSettingsEntity(Long userId);
    
    CustomerSettingsResponse requestLimitUpdate(LimitUpdateRequest request, User customer);
    
    CustomerSettingsResponse approveLimitUpdate(Long settingsId, User manager, String comments);
    
    CustomerSettingsResponse rejectLimitUpdate(Long settingsId, User manager, String reason);
    
    List<CustomerSettingsResponse> getPendingLimitRequests();

    List<CustomerSettingsResponse> getApprovedRequests();
    
    List<CustomerSettingsResponse> getRejectedRequests();

    long getPendingRequestsCount();

    long getApprovedRequestsCount();

    long getRejectedRequestsCount();

    CustomerSettingsResponse updateNotificationPreferences(Long userId, 
                                                          Boolean sms, 
                                                          Boolean email, 
                                                          Boolean alerts);

    CustomerSettingsResponse updateSecuritySettings(Long userId, 
                                                   Boolean twoFactor, 
                                                   Integer autoLogoutMinutes);

    boolean canMakeTransaction(Long userId, java.math.BigDecimal amount);
    
    java.math.BigDecimal getDailyTransactionUsage(Long userId);
}