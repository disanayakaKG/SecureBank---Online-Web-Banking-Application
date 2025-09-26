package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.CreateAccountRequest;
import com.bank.online_web_bank.dto.request.UpdateAccountRequest;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.enums.AccountType;

import java.math.BigDecimal;

public class AccountMapper {
    
    // CreateAccountRequest → Account entity
    public static Account toEntity(CreateAccountRequest request, User user, String accountNumber) {
        if (request == null || user == null) {
            return null;
        }
        
        return Account.builder()
                .accountNumber(accountNumber)
                .accountType(request.getAccountType())
                .user(user)
                .balance(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO)
                .availableBalance(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .build();
    }
    
    // UpdateAccountRequest → Account entity (partial update)
    public static void updateEntity(Account existingAccount, UpdateAccountRequest request) {
        if (existingAccount == null || request == null) {
            return;
        }
        
        // Current Account entity has limited fields that can be updated
        // Contact information and preferences would need to be stored in a separate entity
        // or the Account entity needs enhancement with additional fields
        
        // For now, only basic validations can be performed
        // Extended account features require Account entity enhancement:
        // - Contact preferences (phone, email)
        // - Alert settings (SMS, email alerts)
        // - Branch preferences
        // - Joint account holder information
        
        // The actual update implementation would depend on enhanced Account entity structure
        // Current implementation focuses on validation and mapping logic
    }
    
    // Enhanced Account entity → AccountResponse mapping
    public static AccountResponse toResponse(Account account) {
        if (account == null) {
            return null;
        }
        
        return AccountResponse.builder()
                .accountId(account.getAccountId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .customerId(account.getUser() != null ? account.getUser().getUserId() : null)
                .accountHolderName(account.getUser() != null ? account.getUser().getFullName() : "Unknown")
                .isJointAccount(false) // Would need Account entity enhancement
                .jointAccountHolderName(null) // Would need Account entity enhancement
                .balance(account.getBalance())
                .availableBalance(account.getAvailableBalance())
                .heldAmount(BigDecimal.ZERO) // Would need Account entity enhancement
                .currencyCode("LKR") // Default for Sri Lankan banking
                .status(account.getStatus())
                .interestRate(getDefaultInterestRate(account.getAccountType()))
                .contactNumber(account.getUser() != null ? account.getUser().getPhoneNumber() : null)
                .emailAddress(account.getUser() != null ? account.getUser().getEmail() : null)
                .preferredBranch(null) // Would need Account entity enhancement
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .lastTransactionDate(null) // Would need transaction query
                .lastInterestDate(null) // Would need Account entity enhancement
                .isActive(account.isActive())
                .canTransact(account.isActive())
                .hasJointHolder(false) // Would need Account entity enhancement
                .smsAlerts(null) // Would need Account entity enhancement
                .emailAlerts(null) // Would need Account entity enhancement
                .onlineAccess(true) // Default for online banking
                .createdBy(null) // Would need Account entity enhancement
                .build();
    }
    
    // Account entity → AccountResponse (summary for lists)
    public static AccountResponse toSummaryResponse(Account account) {
        if (account == null) {
            return null;
        }
        
        return AccountResponse.builder()
                .accountId(account.getAccountId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .customerId(account.getUser() != null ? account.getUser().getUserId() : null)
                .accountHolderName(account.getUser() != null ? account.getUser().getFullName() : "Unknown")
                .isJointAccount(false) // Would need Account entity enhancement
                .balance(account.getBalance())
                .availableBalance(account.getAvailableBalance())
                .currencyCode("LKR") // Default for Sri Lankan banking
                .status(account.getStatus())
                .isActive(account.isActive())
                .canTransact(account.isActive())
                .hasJointHolder(false) // Would need Account entity enhancement
                .build();
    }
    
    // ========== VALIDATION METHODS ==========
    
    public static boolean isValidCreateAccountRequest(CreateAccountRequest request) {
        if (request == null) {
            return false;
        }
        
        // Account type is required
        if (request.getAccountType() == null) {
            return false;
        }
        
        // If joint account, joint holder name is required
        if (request.isJointAccount() && 
            (request.getJointAccountHolderName() == null || request.getJointAccountHolderName().trim().isEmpty())) {
            return false;
        }
        
        // Initial deposit validation
        if (request.hasInitialDeposit()) {
            BigDecimal minDeposit = getMinimumInitialDeposit(request.getAccountType());
            if (request.getInitialDeposit().compareTo(minDeposit) < 0) {
                return false;
            }
        }
        
        return true;
    }
    
    public static boolean isValidUpdateAccountRequest(UpdateAccountRequest request, Account existingAccount) {
        if (request == null || existingAccount == null) {
            return false;
        }
        
        // At least one field should be updated
        if (!request.hasAnyUpdate()) {
            return false;
        }
        
        return true;
    }
    
    public static boolean canUserAccessAccount(Account account, Long userId, String userRole) {
        if (account == null || userId == null) {
            return false;
        }
        
        // Customer can only access own accounts
        if ("CUSTOMER".equals(userRole)) {
            return account.getUser() != null && account.getUser().getUserId().equals(userId);
        }
        
        // Staff can access all accounts
        return "CASHIER".equals(userRole) || 
               "BANK_MANAGER".equals(userRole) ||
               "IT_PERSONNEL".equals(userRole);
    }
    
    // ========== HELPER METHODS ==========
    
    private static BigDecimal getDefaultInterestRate(AccountType accountType) {
        switch (accountType) {
            case SAVINGS: return new BigDecimal("0.035"); // 3.5%
            case FIXED_DEPOSIT: return new BigDecimal("0.075"); // 7.5%
            case CURRENT: return BigDecimal.ZERO; // 0%
            default: return BigDecimal.ZERO;
        }
    }
    
    private static BigDecimal getMinimumInitialDeposit(AccountType accountType) {
        switch (accountType) {
            case SAVINGS: return new BigDecimal("500.00");
            case CURRENT: return new BigDecimal("1000.00");
            case FIXED_DEPOSIT: return new BigDecimal("10000.00");
            default: return new BigDecimal("500.00");
        }
    }
    
    // Helper method for account number formatting
    public static String formatAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < 12) {
            return accountNumber;
        }
        
        // Format: (e.g. 123-4567-8901-2345)
        return accountNumber.substring(0, 3) + "-" +
               accountNumber.substring(3, 7) + "-" +
               accountNumber.substring(7, 11) + "-" +
               accountNumber.substring(11);
    }
    
    // Helper method for balance formatting
    public static String formatBalance(BigDecimal balance, String currency) {
        if (balance == null) return "0.00";
        
        String currencyCode = currency != null ? currency : "LKR";
        return String.format("%,.2f %s", balance, currencyCode);
    }
    
    // Create account entity with all required fields
    public static Account createAccountWithDetails(CreateAccountRequest request, User user, 
                                                  String accountNumber) {
        Account account = toEntity(request, user, accountNumber);
        if (account != null) {
            // createdAt and updatedAt are handled automatically by @CreationTimestamp and @UpdateTimestamp
        }
        return account;
    }
}