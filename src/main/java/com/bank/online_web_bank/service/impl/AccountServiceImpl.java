package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.CreateAccountRequest;
import com.bank.online_web_bank.dto.request.UpdateAccountRequest;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.enums.AccountType;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.exception.custom.AccountNotFoundException;
import com.bank.online_web_bank.exception.custom.InsufficientBalanceException;
import com.bank.online_web_bank.exception.custom.ValidationException;
import com.bank.online_web_bank.mapper.AccountMapper;
import com.bank.online_web_bank.repository.AccountRepository;
import com.bank.online_web_bank.repository.TransactionRepository;
import com.bank.online_web_bank.repository.UserRepository;
import com.bank.online_web_bank.service.AccountService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional  
public class AccountServiceImpl implements AccountService {
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    // Note: AuditLogService commented out until implemented
    // @Autowired
    // private AuditLogService auditLogService;
    
    // Banking configuration constants
    private static final int MAX_ACCOUNTS_PER_CUSTOMER = 5;
    private static final int MAX_SAVINGS_ACCOUNTS_PER_CUSTOMER = 2;
    private static final BigDecimal MIN_INITIAL_DEPOSIT = new BigDecimal("500.00");
    private static final BigDecimal MAX_DAILY_WITHDRAWAL = new BigDecimal("50000.00");
    private static final BigDecimal SAVINGS_INTEREST_RATE = new BigDecimal("0.035"); // 3.5% annual
    
    // ========== ACCOUNT CREATION & MANAGEMENT ==========
    
    @Override
    public AccountResponse createAccount(Long customerId, CreateAccountRequest request, User createdBy) {
        // Find the customer by ID
        User customer = userRepository.findById(customerId)
            .orElseThrow(() -> new ValidationException("Customer not found with ID: " + customerId));
        
        // Validate request
        validateCreateAccountRequest(request, customer);
        
        // Check if customer can create more accounts
        if (!canCustomerCreateAccount(customerId, request.getAccountType())) {
            throw new ValidationException("Customer has reached maximum account limit");
        }
        
        // Generate unique account number
        String accountNumber = generateAccountNumber(request.getAccountType());
        
        // Create account entity using actual Account structure
        Account account = Account.builder()
                .accountNumber(accountNumber)
                .accountType(request.getAccountType())
                .user(customer) // Now properly set with the found customer
                .balance(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO)
                .availableBalance(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .build();
        
        // Save account
        Account savedAccount = accountRepository.save(account);
        
        // Log audit (commented out until AuditLogService is created)
        // auditLogService.logAccountCreated(savedAccount, createdBy);
        
        return AccountMapper.toResponse(savedAccount);
    }
    
    @Override
    public AccountResponse updateAccount(Long accountId, UpdateAccountRequest request, User updatedBy) {
        Account account = getAccountEntityById(accountId);
        
        // Validate update permissions
        if (!canUserUpdateAccount(account, updatedBy)) {
            throw new ValidationException("Insufficient permissions to update account");
        }
        
        // Note: Current Account entity has limited updateable fields
        // Future enhancement could add more fields like contact info, etc.
        // For now, only status can be updated through updateAccountStatus method
        
        // Save updated account (timestamp handled by @UpdateTimestamp)
        Account updatedAccount = accountRepository.save(account);
        
        // Log audit (commented out until AuditLogService is created)
        // auditLogService.logAccountUpdated(updatedAccount, updatedBy);
        
        return AccountMapper.toResponse(updatedAccount);
    }
    
    @Override
    public AccountResponse updateAccountStatus(Long accountId, AccountStatus status, User updatedBy, String reason) {
        Account account = getAccountEntityById(accountId);
        
        // Validate status change permissions
        if (!canUserChangeAccountStatus(account, updatedBy)) {
            throw new ValidationException("Insufficient permissions to change account status");
        }
        
        // Validate status transition
        validateStatusTransition(account.getStatus(), status);
        
        account.setStatus(status);
        // updatedAt is handled automatically by @UpdateTimestamp
        
        // Save updated account
        Account updatedAccount = accountRepository.save(account);
        
        // Log audit (commented out until AuditLogService is created)
        // auditLogService.logAccountStatusChanged(updatedAccount, oldStatus, status, reason, updatedBy);
        
        return AccountMapper.toResponse(updatedAccount);
    }
    
    @Override
    @Transactional
    public void hardDeleteAccount(Long accountId, User deletedBy) {
        log.info("Hard deleting account ID: {} by user: {}", accountId, deletedBy.getEmail());
        
        // Get the account first
        Account account = getAccountEntityById(accountId);
        
        // Permission check
        if (!canUserChangeAccountStatus(account, deletedBy)) {
            throw new ValidationException("Insufficient permissions to delete account");
        }
        
        // Business rule: Account balance must be zero
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new ValidationException(
                "Cannot delete account with non-zero balance. Current balance: " + 
                account.getBalance()
            );
        }
        
        // Business rule: Only delete INACTIVE or CLOSED accounts (recommended)
        // If you want to allow deletion of any account status, remove this check
        if (account.getStatus() != AccountStatus.INACTIVE && 
            account.getStatus() != AccountStatus.CLOSED) {
            throw new ValidationException(
                "Can only delete INACTIVE or CLOSED accounts. Current status: " + 
                account.getStatus()
            );
        }
        
        String accountNumber = account.getAccountNumber();
        
        // CASCADE DELETE: Remove all related transactions first to avoid foreign key constraint violations
        // Find all transactions where this account is involved (as sender or receiver)
        List<com.bank.online_web_bank.entity.Transaction> fromTransactions = 
            transactionRepository.findByFromAccountOrderByCreatedAtDesc(account);
        List<com.bank.online_web_bank.entity.Transaction> toTransactions = 
            transactionRepository.findByToAccountOrderByCreatedAtDesc(account);
        
        int totalTransactions = fromTransactions.size() + toTransactions.size();
        
        if (totalTransactions > 0) {
            log.warn("Deleting {} related transactions for account {}", totalTransactions, accountNumber);
            
            // Delete all transactions where this account is the sender
            if (!fromTransactions.isEmpty()) {
                transactionRepository.deleteAll(fromTransactions);
                log.info("Deleted {} transactions where account {} was sender", fromTransactions.size(), accountNumber);
            }
            
            // Delete all transactions where this account is the receiver
            if (!toTransactions.isEmpty()) {
                transactionRepository.deleteAll(toTransactions);
                log.info("Deleted {} transactions where account {} was receiver", toTransactions.size(), accountNumber);
            }
            
            transactionRepository.flush(); // Ensure transaction deletions are committed first
        }
        
        // Log audit before deletion (commented out until AuditLogService is created)
        // auditLogService.logAccountDeleted(account, deletedBy);
        
        // HARD DELETE - permanently remove account from database
        accountRepository.delete(account);
        accountRepository.flush(); // Ensure deletion is committed
        
        log.info("Account {} (ID: {}) and {} related transactions have been permanently deleted from database by {}", 
                 accountNumber, accountId, totalTransactions, deletedBy.getEmail());
    }
    
    // ========== ACCOUNT RETRIEVAL ==========
    
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long accountId) {
        Account account = getAccountEntityById(accountId);
        return AccountMapper.toResponse(account);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Account getAccountEntityById(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getCustomerAccounts(Long customerId) {
        // Find the customer user
        User customer = userRepository.findById(customerId)
            .orElseThrow(() -> new ValidationException("Customer not found with ID: " + customerId));
        
        // Get ALL accounts directly by user - much more efficient
        List<Account> accounts = accountRepository.findByUser(customer);
        log.info("Found {} total accounts for customer ID: {}", accounts.size(), customerId);
        
        // Return ALL active accounts (not just one) - customers should see all their active accounts
        List<AccountResponse> activeAccounts = accounts.stream()
                .filter(account -> account.getStatus() == AccountStatus.ACTIVE)
                .map(AccountMapper::toResponse)
                .collect(Collectors.toList());
        
        log.info("Returning ALL {} active accounts for customer ID: {}", activeAccounts.size(), customerId);
        return activeAccounts;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getCustomerAccountsByType(Long customerId, AccountType accountType) {
        // Using existing repository methods and filtering
        List<Account> accounts = accountRepository.findByAccountType(accountType);
        return accounts.stream()
                .filter(account -> account.getUser() != null && 
                                 account.getUser().getUserId().equals(customerId) &&
                                 account.getStatus() == AccountStatus.ACTIVE)
                .map(AccountMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElse(null);
        return account != null ? AccountMapper.toResponse(account) : null;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AccountResponse> getAllActiveAccounts(Pageable pageable) {
        // Using existing repository method with correct signature
        Page<Account> accounts = accountRepository.findByStatusOrderByCreatedAtDesc(AccountStatus.ACTIVE, pageable);
        return accounts.map(AccountMapper::toResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AccountResponse> searchAccounts(String searchTerm, Pageable pageable) {
        // Basic implementation - can be enhanced later
        Page<Account> accounts = accountRepository.findAll(pageable);
        return accounts.map(AccountMapper::toResponse);
    }
    
    // ========== BALANCE OPERATIONS ==========
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAccountBalance(Long accountId) {
        Account account = getAccountEntityById(accountId);
        return account.getBalance();
    }
    
    @Override
    public BigDecimal creditAccount(Long accountId, BigDecimal amount, String description, User processedBy) {
        // Validate input
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Credit amount must be positive");
        }
        
        Account account = getAccountEntityById(accountId);
        
        // Validate account for credit
        if (!validateAccountForCredit(accountId, amount)) {
            throw new ValidationException("Account cannot be credited");
        }
        
        // Update balances
        BigDecimal newBalance = account.getBalance().add(amount);
        BigDecimal newAvailableBalance = account.getAvailableBalance().add(amount);
        
        account.setBalance(newBalance);
        account.setAvailableBalance(newAvailableBalance);
        // updatedAt is handled automatically by @UpdateTimestamp
        
        // Save account
        Account updatedAccount = accountRepository.save(account);
        
        // Log audit (commented out until AuditLogService is created)
        // auditLogService.logAccountCredited(updatedAccount, amount, description, processedBy);
        
        return updatedAccount.getBalance();
    }
    
    @Override
    public BigDecimal debitAccount(Long accountId, BigDecimal amount, String description, User processedBy) {
        // Validate input
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Debit amount must be positive");
        }
        
        Account account = getAccountEntityById(accountId);
        
        // Validate account for debit
        if (!validateAccountForDebit(accountId, amount)) {
            throw new InsufficientBalanceException("Insufficient balance for debit");
        }
        
        // Update balances
        BigDecimal newBalance = account.getBalance().subtract(amount);
        BigDecimal newAvailableBalance = account.getAvailableBalance().subtract(amount);
        
        account.setBalance(newBalance);
        account.setAvailableBalance(newAvailableBalance);
        // updatedAt is handled automatically by @UpdateTimestamp
        
        // Save account
        Account updatedAccount = accountRepository.save(account);
        
        // Log audit (commented out until AuditLogService is created)
        // auditLogService.logAccountDebited(updatedAccount, amount, description, processedBy);
        
        return updatedAccount.getBalance();
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasSufficientBalance(Long accountId, BigDecimal amount) {
        Account account = getAccountEntityById(accountId);
        return account.getAvailableBalance().compareTo(amount) >= 0;
    }
    
    @Override
    public boolean holdAmount(Long accountId, BigDecimal amount, String description) {
        if (!hasSufficientBalance(accountId, amount)) {
            return false;
        }
        
        Account account = getAccountEntityById(accountId);
        
        // Note: Current Account entity doesn't have heldAmount field
        // For now, just reduce available balance
        BigDecimal newAvailableBalance = account.getAvailableBalance().subtract(amount);
        account.setAvailableBalance(newAvailableBalance);
        
        accountRepository.save(account);
        return true;
    }
    
    @Override
    public boolean releaseHeldAmount(Long accountId, BigDecimal amount, String description) {
        Account account = getAccountEntityById(accountId);
        
        // Note: Current Account entity doesn't have heldAmount field
        // For now, just increase available balance
        BigDecimal newAvailableBalance = account.getAvailableBalance().add(amount);
        account.setAvailableBalance(newAvailableBalance);
        
        accountRepository.save(account);
        return true;
    }
    
    // ========== ACCOUNT VALIDATION ==========
    
    @Override
    @Transactional(readOnly = true)
    public boolean isAccountNumberUnique(String accountNumber) {
        return !accountRepository.existsByAccountNumber(accountNumber);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canUserAccessAccount(Long accountId, User user) {
        Account account = getAccountEntityById(accountId);
        
        // Customer can only access own accounts
        if (user.getRole() == UserRole.CUSTOMER) {
            return account.getUser() != null && account.getUser().getUserId().equals(user.getUserId());
        }
        
        // Staff can access all accounts
        return user.getRole() == UserRole.CASHIER || 
               user.getRole() == UserRole.BANK_MANAGER ||
               user.getRole() == UserRole.IT_PERSONNEL;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isAccountActiveForTransactions(Long accountId) {
        Account account = getAccountEntityById(accountId);
        return account.getStatus() == AccountStatus.ACTIVE;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean validateAccountForDebit(Long accountId, BigDecimal amount) {
        
        // Check if account is active
        if (!isAccountActiveForTransactions(accountId)) {
            return false;
        }
        
        // Check sufficient balance
        if (!hasSufficientBalance(accountId, amount)) {
            return false;
        }
        
        // Check daily withdrawal limit
        if (amount.compareTo(MAX_DAILY_WITHDRAWAL) > 0) {
            return false;
        }
        
        return true;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean validateAccountForCredit(Long accountId, BigDecimal amount) {
        // Check if account is active
        return isAccountActiveForTransactions(accountId);
    }
    
    // ========== ACCOUNT STATISTICS ==========
    
    @Override
    @Transactional(readOnly = true)
    public long getCustomerAccountCount(Long customerId) {
        // Using existing methods and filtering
        List<Account> accounts = accountRepository.findByStatus(AccountStatus.ACTIVE);
        return accounts.stream()
                .filter(account -> account.getUser() != null && 
                                 account.getUser().getUserId().equals(customerId))
                .count();
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCustomerTotalBalance(Long customerId) {
        // Using existing methods and calculating total
        List<Account> accounts = accountRepository.findByStatus(AccountStatus.ACTIVE);
        return accounts.stream()
                .filter(account -> account.getUser() != null && 
                                 account.getUser().getUserId().equals(customerId))
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canCustomerCreateAccount(Long customerId, AccountType accountType) {
        long totalAccounts = getCustomerAccountCount(customerId);
        
        // Check overall account limit
        if (totalAccounts >= MAX_ACCOUNTS_PER_CUSTOMER) {
            return false;
        }
        
        // Check savings account limit
        if (accountType == AccountType.SAVINGS) {
            List<Account> accounts = accountRepository.findByAccountType(AccountType.SAVINGS);
            long savingsAccounts = accounts.stream()
                    .filter(account -> account.getUser() != null && 
                                     account.getUser().getUserId().equals(customerId) &&
                                     account.getStatus() == AccountStatus.ACTIVE)
                    .count();
            return savingsAccounts < MAX_SAVINGS_ACCOUNTS_PER_CUSTOMER;
        }
        
        return true;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getCustomerAccountSummary(Long customerId) {
        return getCustomerAccounts(customerId);
    }
    
    // ========== UTILITY METHODS ==========
    
    @Override
    public String generateAccountNumber(AccountType accountType) {
        String prefix = getAccountTypePrefix(accountType);
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        String random = String.format("%04d", new Random().nextInt(10000));
        
        String accountNumber = prefix + timestamp + random;
        
        // Ensure uniqueness
        while (!isAccountNumberUnique(accountNumber)) {
            random = String.format("%04d", new Random().nextInt(10000));
            accountNumber = prefix + timestamp + random;
        }
        
        return accountNumber;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateInterest(Long accountId) {
        Account account = getAccountEntityById(accountId);
        
        if (account.getAccountType() != AccountType.SAVINGS) {
            return BigDecimal.ZERO;
        }
        
        // Simple monthly interest calculation (annual rate / 12)
        BigDecimal monthlyRate = SAVINGS_INTEREST_RATE.divide(new BigDecimal("12"), 6, RoundingMode.HALF_UP);
        return account.getBalance().multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
    }
    
    @Override
    public boolean applyMonthlyInterest(Long accountId) {
        Account account = getAccountEntityById(accountId);
        
        if (account.getAccountType() != AccountType.SAVINGS) {
            return false;
        }
        
        BigDecimal interest = calculateInterest(accountId);
        
        if (interest.compareTo(BigDecimal.ZERO) > 0) {
            account.setBalance(account.getBalance().add(interest));
            account.setAvailableBalance(account.getAvailableBalance().add(interest));
            // Note: lastInterestDate field doesn't exist in current entity
            
            accountRepository.save(account);
            return true;
        }
        
        return false;
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private void validateCreateAccountRequest(CreateAccountRequest request, User customer) {
        if (request == null) {
            throw new ValidationException("Account creation request cannot be null");
        }
        
        if (request.getAccountType() == null) {
            throw new ValidationException("Account type is required");
        }
        
        if (request.getInitialDeposit() != null && 
            request.getInitialDeposit().compareTo(MIN_INITIAL_DEPOSIT) < 0) {
            throw new ValidationException("Minimum initial deposit is " + MIN_INITIAL_DEPOSIT);
        }
        
        if (request.isJointAccount() && 
            (request.getJointAccountHolderName() == null || request.getJointAccountHolderName().trim().isEmpty())) {
            throw new ValidationException("Joint account holder name is required for joint accounts");
        }
    }
    
    private boolean canUserUpdateAccount(Account account, User user) {
        // Customer can only update own accounts
        if (user.getRole() == UserRole.CUSTOMER) {
            return account.getUser() != null && account.getUser().getUserId().equals(user.getUserId());
        }
        
        // Staff can update all accounts
        return user.getRole() == UserRole.CASHIER || 
               user.getRole() == UserRole.BANK_MANAGER;
    }
    
    private boolean canUserChangeAccountStatus(Account account, User user) {
        // Cashiers, managers and IT personnel can change account status
        return user.getRole() == UserRole.CASHIER ||
               user.getRole() == UserRole.BANK_MANAGER ||
               user.getRole() == UserRole.IT_PERSONNEL;
    }
    
    private void validateStatusTransition(AccountStatus currentStatus, AccountStatus newStatus) {
        // Prevent transition to the same status
        if (currentStatus == newStatus) {
            throw new ValidationException("Account is already in " + currentStatus + " status");
        }
        
        // Define valid status transitions
        if (currentStatus == AccountStatus.ACTIVE) {
            // From ACTIVE, can go to FROZEN, INACTIVE, SUSPENDED, or CLOSED
            if (newStatus != AccountStatus.FROZEN && 
                newStatus != AccountStatus.INACTIVE && 
                newStatus != AccountStatus.SUSPENDED && 
                newStatus != AccountStatus.CLOSED) {
                throw new ValidationException("Invalid status transition from ACTIVE to " + newStatus);
            }
        } else if (currentStatus == AccountStatus.FROZEN) {
            // From FROZEN, can go back to ACTIVE, change to INACTIVE/SUSPENDED, or be CLOSED
            if (newStatus != AccountStatus.ACTIVE && 
                newStatus != AccountStatus.INACTIVE && 
                newStatus != AccountStatus.SUSPENDED && 
                newStatus != AccountStatus.CLOSED) {
                throw new ValidationException("Invalid status transition from FROZEN to " + newStatus);
            }
        } else if (currentStatus == AccountStatus.INACTIVE) {
            // From INACTIVE, can go back to ACTIVE, change to FROZEN/SUSPENDED, or be CLOSED
            if (newStatus != AccountStatus.ACTIVE && 
                newStatus != AccountStatus.FROZEN && 
                newStatus != AccountStatus.SUSPENDED && 
                newStatus != AccountStatus.CLOSED) {
                throw new ValidationException("Invalid status transition from INACTIVE to " + newStatus);
            }
        } else if (currentStatus == AccountStatus.SUSPENDED) {
            // From SUSPENDED, can go back to ACTIVE, change to FROZEN/INACTIVE, or be CLOSED
            if (newStatus != AccountStatus.ACTIVE && 
                newStatus != AccountStatus.FROZEN && 
                newStatus != AccountStatus.INACTIVE && 
                newStatus != AccountStatus.CLOSED) {
                throw new ValidationException("Invalid status transition from SUSPENDED to " + newStatus);
            }
        } else if (currentStatus == AccountStatus.CLOSED) {
            // From CLOSED, can only be reopened to ACTIVE (with proper authorization)
            // This allows account reactivation but only through proper channels
            if (newStatus != AccountStatus.ACTIVE) {
                throw new ValidationException("Closed accounts can only be reopened to ACTIVE status");
            }
            // Note: Additional business logic validation (like checking balance, approval requirements)
            // should be handled in the calling method before reaching this validation
        }
    }
    
    private String getAccountTypePrefix(AccountType accountType) {
        switch (accountType) {
            case SAVINGS: return "SAV";
            case CURRENT: return "CUR";
            case FIXED_DEPOSIT: return "FD";
            default: return "ACC";
        }
    }
    
    // ========== NEW METHODS FOR CASHIER ACCOUNT MANAGEMENT ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllActiveAccountsForStaff(String searchTerm, String accountType, int page, int size) {
        // Get ALL accounts (not just active) - cashiers need to see frozen/deactivated accounts too
        List<Account> accounts = accountRepository.findAll();
        
        // Filter by account type if specified
        if (accountType != null && !accountType.isEmpty()) {
            AccountType type = AccountType.valueOf(accountType);
            accounts = accounts.stream()
                .filter(account -> account.getAccountType() == type)
                .collect(Collectors.toList());
        }
        
        // Filter by search term if specified
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            String term = searchTerm.toLowerCase().trim();
            accounts = accounts.stream()
                .filter(account -> 
                    account.getAccountNumber().toLowerCase().contains(term) ||
                    (account.getUser() != null && 
                     (account.getUser().getFirstName().toLowerCase().contains(term) ||
                      account.getUser().getLastName().toLowerCase().contains(term) ||
                      account.getUser().getEmail().toLowerCase().contains(term)))
                )
                .collect(Collectors.toList());
        }
        
        // Simple pagination (college level)
        int startIndex = page * size;
        int endIndex = Math.min(startIndex + size, accounts.size());
        
        if (startIndex >= accounts.size()) {
            return List.of(); // Empty list if page is out of range
        }
        
        List<Account> paginatedAccounts = accounts.subList(startIndex, endIndex);
        
        log.info("Retrieved {} accounts (page {}, size {}) with search: '{}', type: '{}' - INCLUDING frozen/deactivated", 
                paginatedAccounts.size(), page, size, searchTerm, accountType);
        
        return paginatedAccounts.stream()
                .map(AccountMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public AccountResponse updateAccountStatus(Long accountId, String action, User updatedBy) {
        Account account = getAccountEntityById(accountId);
        
        log.info("Updating account {} status with action: {} by user: {}", 
                accountId, action, updatedBy.getUserId());
        
        switch (action.toUpperCase()) {
            case "FREEZE":
                account.setStatus(AccountStatus.FROZEN);
                break;
            case "DEACTIVATE":
                account.setStatus(AccountStatus.INACTIVE);
                break;
            case "DELETE":
                // Only allow delete if balance is zero
                if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
                    throw new ValidationException("Cannot delete account with non-zero balance. Current balance: Rs. " 
                            + account.getBalance());
                }
                // Soft delete - mark as closed instead of hard delete
                account.setStatus(AccountStatus.CLOSED);
                break;
            case "ACTIVATE":
                account.setStatus(AccountStatus.ACTIVE);
                break;
            default:
                throw new ValidationException("Invalid action: " + action + ". Allowed: FREEZE, DEACTIVATE, DELETE, ACTIVATE");
        }
        
        Account savedAccount = accountRepository.save(account);
        
        log.info("Account {} status updated to {} successfully", accountId, savedAccount.getStatus());
        
        return AccountMapper.toResponse(savedAccount);
    }
}