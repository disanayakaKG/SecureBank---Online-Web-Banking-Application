package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.LimitUpdateRequest;
import com.bank.online_web_bank.dto.response.CustomerSettingsResponse;
import com.bank.online_web_bank.entity.CustomerSettings;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.enums.TransactionStatus;
import com.bank.online_web_bank.exception.custom.InvalidTransactionException;
import com.bank.online_web_bank.repository.CustomerSettingsRepository;
import com.bank.online_web_bank.repository.TransactionRepository;
import com.bank.online_web_bank.repository.UserRepository;
import com.bank.online_web_bank.service.CustomerSettingsService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class CustomerSettingsServiceImpl implements CustomerSettingsService {
    
    @Autowired
    private CustomerSettingsRepository customerSettingsRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Default limits
    private static final BigDecimal DEFAULT_DAILY_LIMIT = new BigDecimal("100000"); // LKR 100,000
    private static final BigDecimal DEFAULT_PER_TRANSACTION_LIMIT = new BigDecimal("50000"); // LKR 50,000
    private static final BigDecimal DEFAULT_MONTHLY_LIMIT = new BigDecimal("1000000"); // LKR 1,000,000
    
    @Override
    @Transactional(readOnly = true)
    public CustomerSettingsResponse getCustomerSettings(Long userId) {
        CustomerSettings settings = getCustomerSettingsEntity(userId);
        log.info("Getting settings for user {}: Daily={}, PerTrans={}, Monthly={}, Status={}", 
            userId, settings.getDailyTransactionLimit(), settings.getPerTransactionLimit(), 
            settings.getMonthlyTransactionLimit(), settings.getRequestStatus());
        return mapToResponse(settings);
    }
    
    @Override
    public CustomerSettings getCustomerSettingsEntity(Long userId) {
        return customerSettingsRepository.findByUser_UserId(userId)
            .orElseGet(() -> createDefaultSettings(userId));
    }
    
    @Override
    public CustomerSettingsResponse requestLimitUpdate(LimitUpdateRequest request, User customer) {
        CustomerSettings settings = getCustomerSettingsEntity(customer.getUserId());
        
        // Check if user can request limit increase
        if (!settings.canRequestLimitIncrease()) {
            throw new InvalidTransactionException("You already have a pending limit request. Please wait for approval or contact support.");
        }
        
        // If user has an approved request, log that we're replacing it with a new request
        if (settings.getRequestStatus() == CustomerSettings.RequestStatus.APPROVED) {
            log.info("User {} is submitting a new limit request, replacing previous approved request", customer.getUserId());
        }
        
        // Validate requested limits are higher than current
        validateLimitIncrease(settings, request);
        
        // Update request details
        settings.setRequestedDailyLimit(request.getRequestedDailyLimit());
        settings.setRequestedPerTransactionLimit(request.getRequestedPerTransactionLimit());
        settings.setRequestedMonthlyLimit(request.getRequestedMonthlyLimit());
        settings.setRequestReason(request.getRequestReason());
        settings.setRequestDate(LocalDateTime.now());
        settings.setRequestStatus(CustomerSettings.RequestStatus.PENDING);
        
        CustomerSettings savedSettings = customerSettingsRepository.save(settings);
        
        log.info("Limit update request created for user: {} - Daily: {}, Per Transaction: {}, Monthly: {}", 
            customer.getUserId(), request.getRequestedDailyLimit(), 
            request.getRequestedPerTransactionLimit(), request.getRequestedMonthlyLimit());
        
        return mapToResponse(savedSettings);
    }
    
    @Override
    public CustomerSettingsResponse approveLimitUpdate(Long settingsId, User manager, String comments) {
        CustomerSettings settings = customerSettingsRepository.findById(settingsId)
            .orElseThrow(() -> new RuntimeException("Settings not found"));
        
        if (settings.getRequestStatus() != CustomerSettings.RequestStatus.PENDING) {
            throw new InvalidTransactionException("Only pending requests can be approved");
        }
        
        log.info("Before approval - Settings ID: {}, Daily Limit: {}, Requested Daily: {}", 
            settingsId, settings.getDailyTransactionLimit(), settings.getRequestedDailyLimit());
        
        // Set approval details first
        settings.setApprovedBy(manager.getUserId());
        settings.setApprovalDate(LocalDateTime.now());
        settings.setApprovalComments(comments);
        settings.setRequestStatus(CustomerSettings.RequestStatus.APPROVED);
        
        // Apply the approved limits (this must be done after setting status to APPROVED)
        settings.applyApprovedLimits();
        
        log.info("After applyApprovedLimits - Daily Limit: {}, Per Trans: {}, Monthly: {}", 
            settings.getDailyTransactionLimit(), settings.getPerTransactionLimit(), settings.getMonthlyTransactionLimit());
        
        CustomerSettings savedSettings = customerSettingsRepository.save(settings);
        
        log.info("After save - Daily Limit: {}, Per Trans: {}, Monthly: {}", 
            savedSettings.getDailyTransactionLimit(), savedSettings.getPerTransactionLimit(), savedSettings.getMonthlyTransactionLimit());
        
        return mapToResponse(savedSettings);
    }
    
    @Override
    public CustomerSettingsResponse rejectLimitUpdate(Long settingsId, User manager, String reason) {
        CustomerSettings settings = customerSettingsRepository.findById(settingsId)
            .orElseThrow(() -> new RuntimeException("Settings not found"));
        
        if (settings.getRequestStatus() != CustomerSettings.RequestStatus.PENDING) {
            throw new InvalidTransactionException("Only pending requests can be rejected");
        }
        
        // Clear request data and mark as rejected
        settings.setRequestedDailyLimit(null);
        settings.setRequestedPerTransactionLimit(null);
        settings.setRequestedMonthlyLimit(null);
        settings.setRequestStatus(CustomerSettings.RequestStatus.REJECTED);
        settings.setApprovedBy(manager.getUserId());
        settings.setApprovalDate(LocalDateTime.now());
        settings.setApprovalComments(reason);
        
        CustomerSettings savedSettings = customerSettingsRepository.save(settings);
        
        log.info("Limit update rejected by manager: {} for settings ID: {}", 
            manager.getUserId(), settingsId);
        
        return mapToResponse(savedSettings);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CustomerSettingsResponse> getPendingLimitRequests() {
        List<CustomerSettings> pendingRequests = customerSettingsRepository
            .findByRequestStatusOrderByRequestDateAsc(CustomerSettings.RequestStatus.PENDING);
        
        return pendingRequests.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CustomerSettingsResponse> getApprovedRequests() {
        List<CustomerSettings> approvedRequests = customerSettingsRepository
            .findByRequestStatusOrderByRequestDateDesc(CustomerSettings.RequestStatus.APPROVED);
        
        return approvedRequests.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CustomerSettingsResponse> getRejectedRequests() {
        List<CustomerSettings> rejectedRequests = customerSettingsRepository
            .findByRequestStatusOrderByRequestDateDesc(CustomerSettings.RequestStatus.REJECTED);
        
        return rejectedRequests.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public long getPendingRequestsCount() {
        return customerSettingsRepository.countPendingRequests();
    }
    
    @Override
    @Transactional(readOnly = true)
    public long getApprovedRequestsCount() {
        return customerSettingsRepository.countApprovedRequests();
    }
    
    @Override
    @Transactional(readOnly = true)
    public long getRejectedRequestsCount() {
        return customerSettingsRepository.countRejectedRequests();
    }
    
    @Override
    public CustomerSettingsResponse updateNotificationPreferences(Long userId, 
                                                                 Boolean sms, 
                                                                 Boolean email, 
                                                                 Boolean alerts) {
        CustomerSettings settings = getCustomerSettingsEntity(userId);
        
        if (sms != null) settings.setSmsNotifications(sms);
        if (email != null) settings.setEmailNotifications(email);
        if (alerts != null) settings.setTransactionAlerts(alerts);
        
        CustomerSettings savedSettings = customerSettingsRepository.save(settings);
        return mapToResponse(savedSettings);
    }
    
    @Override
    public CustomerSettingsResponse updateSecuritySettings(Long userId, 
                                                          Boolean twoFactor, 
                                                          Integer autoLogoutMinutes) {
        CustomerSettings settings = getCustomerSettingsEntity(userId);
        
        if (twoFactor != null) settings.setTwoFactorEnabled(twoFactor);
        if (autoLogoutMinutes != null) settings.setAutoLogoutMinutes(autoLogoutMinutes);
        
        CustomerSettings savedSettings = customerSettingsRepository.save(settings);
        return mapToResponse(savedSettings);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canMakeTransaction(Long userId, BigDecimal amount) {
        CustomerSettings settings = getCustomerSettingsEntity(userId);
        
        // Check per transaction limit
        BigDecimal perTransactionLimit = settings.getPerTransactionLimit() != null ? 
            settings.getPerTransactionLimit() : DEFAULT_PER_TRANSACTION_LIMIT;
        
        if (amount.compareTo(perTransactionLimit) > 0) {
            return false;
        }
        
        // Check daily limit
        BigDecimal dailyLimit = settings.getDailyTransactionLimit() != null ? 
            settings.getDailyTransactionLimit() : DEFAULT_DAILY_LIMIT;
        
        BigDecimal dailyUsage = getDailyTransactionUsage(userId);
        return dailyUsage.add(amount).compareTo(dailyLimit) <= 0;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getDailyTransactionUsage(Long userId) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        List<Transaction> todayTransactions = transactionRepository
            .findByInitiatedByUserIdAndCreatedAtBetweenAndStatusIn(
                userId, startOfDay, endOfDay, 
                List.of(TransactionStatus.COMPLETED, TransactionStatus.PENDING));
        
        return todayTransactions.stream()
            .map(Transaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Helper methods
    private CustomerSettings createDefaultSettings(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        CustomerSettings settings = CustomerSettings.builder()
            .user(user)
            .dailyTransactionLimit(DEFAULT_DAILY_LIMIT)
            .perTransactionLimit(DEFAULT_PER_TRANSACTION_LIMIT)
            .monthlyTransactionLimit(DEFAULT_MONTHLY_LIMIT)
            .requestStatus(CustomerSettings.RequestStatus.NONE)
            .smsNotifications(true)
            .emailNotifications(true)
            .transactionAlerts(true)
            .twoFactorEnabled(false)
            .autoLogoutMinutes(30)
            .build();
        
        return customerSettingsRepository.save(settings);
    }
    
    private void validateLimitIncrease(CustomerSettings current, LimitUpdateRequest request) {
        BigDecimal currentDaily = current.getDailyTransactionLimit() != null ? 
            current.getDailyTransactionLimit() : DEFAULT_DAILY_LIMIT;
        BigDecimal currentPerTransaction = current.getPerTransactionLimit() != null ? 
            current.getPerTransactionLimit() : DEFAULT_PER_TRANSACTION_LIMIT;
        BigDecimal currentMonthly = current.getMonthlyTransactionLimit() != null ? 
            current.getMonthlyTransactionLimit() : DEFAULT_MONTHLY_LIMIT;
        
        log.info("Validating limit increase - Current daily: {}, Requested daily: {}", 
            currentDaily, request.getRequestedDailyLimit());
        
        if (request.getRequestedDailyLimit() != null && 
            request.getRequestedDailyLimit().compareTo(currentDaily) <= 0) {
            throw new InvalidTransactionException("Requested daily limit must be higher than current limit of " + currentDaily);
        }
        
        if (request.getRequestedPerTransactionLimit() != null && 
            request.getRequestedPerTransactionLimit().compareTo(currentPerTransaction) <= 0) {
            throw new InvalidTransactionException("Requested per transaction limit must be higher than current limit");
        }
        
        if (request.getRequestedMonthlyLimit() != null && 
            request.getRequestedMonthlyLimit().compareTo(currentMonthly) <= 0) {
            throw new InvalidTransactionException("Requested monthly limit must be higher than current limit");
        }
    }
    
    private CustomerSettingsResponse mapToResponse(CustomerSettings settings) {
        User user = settings.getUser();
        BigDecimal dailyUsage = getDailyTransactionUsage(user.getUserId());
        
        // Get approved by user name if available
        String approvedByName = null;
        if (settings.getApprovedBy() != null) {
            User approver = userRepository.findById(settings.getApprovedBy()).orElse(null);
            if (approver != null) {
                approvedByName = approver.getFirstName() + " " + approver.getLastName();
            }
        }
        
        log.info("Mapping response for user {}: dailyLimit={}, perTransLimit={}, monthlyLimit={}", 
            user.getUserId(), settings.getDailyTransactionLimit(), 
            settings.getPerTransactionLimit(), settings.getMonthlyTransactionLimit());
        
        return CustomerSettingsResponse.builder()
            .settingsId(settings.getSettingsId())
            .userId(user.getUserId())
            .customerName(user.getFirstName() + " " + user.getLastName())
            .customerEmail(user.getEmail())
            .dailyTransactionLimit(settings.getDailyTransactionLimit() != null ? 
                settings.getDailyTransactionLimit() : DEFAULT_DAILY_LIMIT)
            .perTransactionLimit(settings.getPerTransactionLimit() != null ? 
                settings.getPerTransactionLimit() : DEFAULT_PER_TRANSACTION_LIMIT)
            .monthlyTransactionLimit(settings.getMonthlyTransactionLimit() != null ? 
                settings.getMonthlyTransactionLimit() : DEFAULT_MONTHLY_LIMIT)
            .requestedDailyLimit(settings.getRequestedDailyLimit())
            .requestedPerTransactionLimit(settings.getRequestedPerTransactionLimit())
            .requestedMonthlyLimit(settings.getRequestedMonthlyLimit())
            .requestStatus(settings.getRequestStatus())
            .requestReason(settings.getRequestReason())
            .requestDate(settings.getRequestDate())
            .approvedBy(settings.getApprovedBy())
            .approvedByName(approvedByName)
            .approvalDate(settings.getApprovalDate())
            .approvalComments(settings.getApprovalComments())
            .smsNotifications(settings.getSmsNotifications())
            .emailNotifications(settings.getEmailNotifications())
            .transactionAlerts(settings.getTransactionAlerts())
            .twoFactorEnabled(settings.getTwoFactorEnabled())
            .autoLogoutMinutes(settings.getAutoLogoutMinutes())
            .dailyUsage(dailyUsage)
            .createdAt(settings.getCreatedAt())
            .updatedAt(settings.getUpdatedAt())
            .build();
    }
}