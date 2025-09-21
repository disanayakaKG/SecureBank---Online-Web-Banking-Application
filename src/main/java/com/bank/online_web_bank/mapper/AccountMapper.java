package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.CreateAccountRequest;
import com.bank.online_web_bank.dto.request.UpdateAccountRequest;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.enums.AccountType;

import java.math.BigDecimal;

/**
 * AccountMapper - Maps between Account entities and DTOs
 * Following existing UserMapper pattern
 */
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
        
        // Note: The current Account entity only has basic fields
        // Extended account information would need to be stored elsewhere
        // or the Account entity needs to be enhanced with additional fields
        
        // For now, we can only update what exists in the entity
        // Any additional fields would require Account entity enhancement
        
        // Update timestamp is handled automatically by @UpdateTimestamp
    }
    
    // Account entity → AccountResponse
    public static AccountResponse toResponse(Account account) {
        if (account == null) {
            return null;
        }
        
        return AccountResponse.builder()
                .accountId(account.getAccountId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .accountTypeDisplayName(getAccountTypeDisplayName(account.getAccountType()))
                .customerId(account.getUser() != null ? account.getUser().getUserId() : null)
                .accountHolderName(account.getUser() != null ? account.getUser().getFullName() : "Unknown")
                .isJointAccount(false) // Default since not in entity
                .jointAccountHolderName(null) // Not available in current entity
                .balance(account.getBalance())
                .availableBalance(account.getAvailableBalance())
                .heldAmount(BigDecimal.ZERO) // Not available in current entity
                .currencyCode("LKR") // Default currency
                .status(account.getStatus())
                .statusDisplayName(getAccountStatusDisplayName(account.getStatus()))
                .interestRate(getDefaultInterestRate(account.getAccountType()))
                .branchCode("BR001") // Default branch
                .contactNumber(account.getUser() != null ? account.getUser().getPhoneNumber() : null)
                .emailAddress(account.getUser() != null ? account.getUser().getEmail() : null)
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .lastTransactionDate(null) // Not available in current entity
                .lastInterestDate(null) // Not available in current entity
                .isActive(account.isActive())
                .canTransact(account.isActive())
                .hasJointHolder(false) // Default since not in entity
                .createdBy(null) // Not available in current entity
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
                .accountTypeDisplayName(getAccountTypeDisplayName(account.getAccountType()))
                .customerId(account.getUser() != null ? account.getUser().getUserId() : null)
                .accountHolderName(account.getUser() != null ? account.getUser().getFullName() : "Unknown")
                .isJointAccount(false) // Default since not in entity
                .balance(account.getBalance())
                .availableBalance(account.getAvailableBalance())
                .currencyCode("LKR") // Default currency
                .status(account.getStatus())
                .statusDisplayName(getAccountStatusDisplayName(account.getStatus()))
                .isActive(account.isActive())
                .canTransact(account.isActive())
                .hasJointHolder(false) // Default since not in entity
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
    
    private static String getAccountTypeDisplayName(AccountType accountType) {
        if (accountType == null) return "Unknown";
        
        switch (accountType) {
            case SAVINGS: return "Savings Account";
            case CURRENT: return "Current Account";
            case FIXED_DEPOSIT: return "Fixed Deposit";
            default: return accountType.name();
        }
    }
    
    private static String getAccountStatusDisplayName(AccountStatus status) {
        if (status == null) return "Unknown";
        
        switch (status) {
            case ACTIVE: return "Active";
            case SUSPENDED: return "Suspended";
            case CLOSED: return "Closed";
            case PENDING: return "Pending";
            default: return status.name();
        }
    }
    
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
        
        // Format: XXX-XXXX-XXXX-XXXX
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