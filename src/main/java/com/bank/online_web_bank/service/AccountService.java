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
    
    /**
     * Create new account for customer
     * @param customerId Account creation details
     * @param request Customer who owns the account
     * @param createdBy User who created the account (cashier/manager)
     * @return AccountResponse with created account details
     */
    AccountResponse createAccount(Long customerId, CreateAccountRequest request, User createdBy);
    
    /**
     * Update account information
     * @param accountId Account ID
     * @param request Update details
     * @param updatedBy User making the update
     * @return Updated AccountResponse
     */
    AccountResponse updateAccount(Long accountId, UpdateAccountRequest request, User updatedBy);
    
    /**
     * Change account status (activate, suspend, close)
     * @param accountId Account ID
     * @param status New status
     * @param updatedBy User making the change
     * @param reason Reason for status change
     * @return Updated AccountResponse
     */
    AccountResponse updateAccountStatus(Long accountId, AccountStatus status, User updatedBy, String reason);
    
    // ========== ACCOUNT RETRIEVAL ==========
    
    /**
     * Get account by ID
     * @param accountId Account ID
     * @return AccountResponse or null if not found
     */
    AccountResponse getAccountById(Long accountId);
    
    /**
     * Get account entity by ID (for internal service use)
     * @param accountId Account ID
     * @return Account entity
     */
    Account getAccountEntityById(Long accountId);
    
    /**
     * Get all accounts for a customer
     * @param customerId Customer ID
     * @return List of customer's accounts
     */
    List<AccountResponse> getCustomerAccounts(Long customerId);
    
    /**
     * Get accounts by type for a customer
     * @param customerId Customer ID
     * @param accountType Account type
     * @return List of accounts of specific type
     */
    List<AccountResponse> getCustomerAccountsByType(Long customerId, AccountType accountType);
    
    /**
     * Search accounts by account number
     * @param accountNumber Account number
     * @return AccountResponse or null if not found
     */
    AccountResponse getAccountByNumber(String accountNumber);
    
    /**
     * Get all active accounts (for cashier/manager)
     * @param pageable Pagination parameters
     * @return Page of active accounts
     */
    Page<AccountResponse> getAllActiveAccounts(Pageable pageable);
    
    /**
     * Search accounts by customer name or account number
     * @param searchTerm Search term
     * @param pageable Pagination parameters
     * @return Page of matching accounts
     */
    Page<AccountResponse> searchAccounts(String searchTerm, Pageable pageable);
    
    /**
     * Get all active accounts for staff (with search and filter)
     * @param searchTerm Search term (optional)
     * @param accountType Account type filter (optional)
     * @param page Page number
     * @param size Page size
     * @return List of active accounts
     */
    List<AccountResponse> getAllActiveAccountsForStaff(String searchTerm, String accountType, int page, int size);
    
    /**
     * Update account status with action string (for cashier)
     * @param accountId Account ID
     * @param action Action string (FREEZE, DEACTIVATE, DELETE)
     * @param updatedBy User making the change
     * @return Updated AccountResponse
     */
    AccountResponse updateAccountStatus(Long accountId, String action, User updatedBy);
    
    // ========== BALANCE OPERATIONS ==========
    
    /**
     * Get current account balance
     * @param accountId Account ID
     * @return Current balance
     */
    BigDecimal getAccountBalance(Long accountId);
    
    /**
     * Credit amount to account (deposit)
     * @param accountId Account ID
     * @param amount Amount to credit
     * @param description Transaction description
     * @param processedBy User processing the transaction
     * @return Updated account balance
     */
    BigDecimal creditAccount(Long accountId, BigDecimal amount, String description, User processedBy);
    
    /**
     * Debit amount from account (withdrawal)
     * @param accountId Account ID
     * @param amount Amount to debit
     * @param description Transaction description
     * @param processedBy User processing the transaction
     * @return Updated account balance
     */
    BigDecimal debitAccount(Long accountId, BigDecimal amount, String description, User processedBy);
    
    /**
     * Check if account has sufficient balance
     * @param accountId Account ID
     * @param amount Amount to check
     * @return true if sufficient balance available
     */
    boolean hasSufficientBalance(Long accountId, BigDecimal amount);
    
    /**
     * Hold amount in account (for pending transactions)
     * @param accountId Account ID
     * @param amount Amount to hold
     * @param description Hold description
     * @return true if hold successful
     */
    boolean holdAmount(Long accountId, BigDecimal amount, String description);
    
    /**
     * Release held amount
     * @param accountId Account ID
     * @param amount Amount to release
     * @param description Release description
     * @return true if release successful
     */
    boolean releaseHeldAmount(Long accountId, BigDecimal amount, String description);
    
    // ========== ACCOUNT VALIDATION ==========
    
    /**
     * Check if account number is unique
     * @param accountNumber Account number to check
     * @return true if account number is unique
     */
    boolean isAccountNumberUnique(String accountNumber);
    
    /**
     * Validate if user can access account
     * @param accountId Account ID
     * @param user User requesting access
     * @return true if user can access account
     */
    boolean canUserAccessAccount(Long accountId, User user);
    
    /**
     * Check if account is active for transactions
     * @param accountId Account ID
     * @return true if account is active
     */
    boolean isAccountActiveForTransactions(Long accountId);
    
    /**
     * Validate account for debit operation
     * @param accountId Account ID
     * @param amount Amount to debit
     * @return true if debit is allowed
     */
    boolean validateAccountForDebit(Long accountId, BigDecimal amount);
    
    /**
     * Validate account for credit operation
     * @param accountId Account ID
     * @param amount Amount to credit
     * @return true if credit is allowed
     */
    boolean validateAccountForCredit(Long accountId, BigDecimal amount);
    
    // ========== ACCOUNT STATISTICS ==========
    
    /**
     * Get total number of accounts for customer
     * @param customerId Customer ID
     * @return Total account count
     */
    long getCustomerAccountCount(Long customerId);
    
    /**
     * Get total balance across all customer accounts
     * @param customerId Customer ID
     * @return Total balance
     */
    BigDecimal getCustomerTotalBalance(Long customerId);
    
    /**
     * Check if customer can create more accounts
     * @param customerId Customer ID
     * @param accountType Type of account to create
     * @return true if customer can create more accounts
     */
    boolean canCustomerCreateAccount(Long customerId, AccountType accountType);
    
    /**
     * Get account summary for customer
     * @param customerId Customer ID
     * @return List of account summaries
     */
    List<AccountResponse> getCustomerAccountSummary(Long customerId);
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Generate unique account number
     * @param accountType Account type
     * @return Generated account number
     */
    String generateAccountNumber(AccountType accountType);
    
    /**
     * Calculate interest for savings account
     * @param accountId Account ID
     * @return Interest amount
     */
    BigDecimal calculateInterest(Long accountId);
    
    /**
     * Apply monthly interest to savings accounts
     * @param accountId Account ID
     * @return true if interest applied successfully
     */
    boolean applyMonthlyInterest(Long accountId);
}