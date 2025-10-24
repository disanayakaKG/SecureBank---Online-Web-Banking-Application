package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.CreateAccountRequest;
import com.bank.online_web_bank.dto.request.UpdateAccountRequest;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.enums.AccountType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    
    // ========== ACCOUNT CREATION & MANAGEMENT ==========
    
    AccountResponse createAccount(Long customerId, CreateAccountRequest request, User createdBy);
    
    AccountResponse updateAccount(Long accountId, UpdateAccountRequest request, User updatedBy);
    
    AccountResponse updateAccountStatus(Long accountId, AccountStatus status, User updatedBy, String reason);
    
    void hardDeleteAccount(Long accountId, User deletedBy);
    
    // ========== ACCOUNT RETRIEVAL ==========

    AccountResponse getAccountById(Long accountId);
    
    Account getAccountEntityById(Long accountId);

    List<AccountResponse> getCustomerAccounts(Long customerId);
    
    List<AccountResponse> getCustomerAccountsByType(Long customerId, AccountType accountType);

    AccountResponse getAccountByNumber(String accountNumber);
    
    Page<AccountResponse> getAllActiveAccounts(Pageable pageable);
    
    Page<AccountResponse> searchAccounts(String searchTerm, Pageable pageable);
    
    List<AccountResponse> getAllActiveAccountsForStaff(String searchTerm, String accountType, int page, int size);
    
    AccountResponse updateAccountStatus(Long accountId, String action, User updatedBy);
    
    BigDecimal getAccountBalance(Long accountId);

    BigDecimal creditAccount(Long accountId, BigDecimal amount, String description, User processedBy);

    BigDecimal debitAccount(Long accountId, BigDecimal amount, String description, User processedBy);
    
    boolean hasSufficientBalance(Long accountId, BigDecimal amount);

    boolean holdAmount(Long accountId, BigDecimal amount, String description);
    
    boolean releaseHeldAmount(Long accountId, BigDecimal amount, String description);
    
    // ========== ACCOUNT VALIDATION ==========

    boolean isAccountNumberUnique(String accountNumber);

    boolean canUserAccessAccount(Long accountId, User user);

    boolean isAccountActiveForTransactions(Long accountId);

    boolean validateAccountForDebit(Long accountId, BigDecimal amount);

    boolean validateAccountForCredit(Long accountId, BigDecimal amount);
    
    // ========== ACCOUNT STATISTICS ==========

    long getCustomerAccountCount(Long customerId);

    BigDecimal getCustomerTotalBalance(Long customerId);

    boolean canCustomerCreateAccount(Long customerId, AccountType accountType);

    List<AccountResponse> getCustomerAccountSummary(Long customerId);
    
    // ========== UTILITY METHODS ==========

    String generateAccountNumber(AccountType accountType);

    BigDecimal calculateInterest(Long accountId);

    boolean applyMonthlyInterest(Long accountId);
}