package com.bank.online_web_bank.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    // Basic finder methods
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByUser(User user);
    Page<Account> findByUser(User user, Pageable pageable);
    
    // Account number validation
    boolean existsByAccountNumber(String accountNumber);
    
    // Status-based queries using correct field names
    List<Account> findByStatus(AccountStatus status);
    List<Account> findByUserAndStatus(User user, AccountStatus status);
    Page<Account> findByStatusOrderByCreatedAtDesc(AccountStatus status, Pageable pageable);
    
    // Active accounts queries
    @Query("SELECT a FROM Account a WHERE a.status = 'ACTIVE'")
    List<Account> findActiveAccounts();
    
    @Query("SELECT a FROM Account a WHERE a.user = :user AND a.status = 'ACTIVE'")
    List<Account> findActiveAccountsByUser(@Param("user") User user);
    
    // Inactive accounts using correct field names
    @Query("SELECT a FROM Account a WHERE a.status = 'SUSPENDED' OR a.status = 'CLOSED'")
    List<Account> findInactiveAccounts();
    
    @Query("SELECT a FROM Account a WHERE (a.status = 'SUSPENDED' OR a.status = 'CLOSED') AND a.updatedAt < :cutoffDate")
    List<Account> findInactiveAccountsBefore(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Account type queries
    List<Account> findByAccountType(AccountType accountType);
    List<Account> findByUserAndAccountType(User user, AccountType accountType);
    Page<Account> findByAccountTypeAndStatus(AccountType accountType, AccountStatus status, Pageable pageable);
    
    // Balance queries using correct field names
    @Query("SELECT a FROM Account a WHERE a.balance >= :minBalance")
    List<Account> findAccountsWithMinBalance(@Param("minBalance") BigDecimal minBalance);
    
    @Query("SELECT a FROM Account a WHERE a.balance BETWEEN :minBalance AND :maxBalance")
    List<Account> findAccountsByBalanceRange(@Param("minBalance") BigDecimal minBalance, @Param("maxBalance") BigDecimal maxBalance);
    
    @Query("SELECT a FROM Account a WHERE a.availableBalance < :threshold AND a.status = 'ACTIVE'")
    List<Account> findLowBalanceAccounts(@Param("threshold") BigDecimal threshold);
    
    // User account statistics
    @Query("SELECT COUNT(a) FROM Account a WHERE a.user = :user AND a.status = 'ACTIVE'")
    Long countActiveAccountsByUser(@Param("user") User user);
    
    @Query("SELECT COUNT(a) FROM Account a WHERE a.user = :user")
    Long countAllAccountsByUser(@Param("user") User user);
    
    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.user = :user AND a.status = 'ACTIVE'")
    BigDecimal getTotalBalanceByUser(@Param("user") User user);
    
    // Search queries using method query derivation
    List<Account> findByUserAndAccountNumberContaining(User user, String accountNumber);
    
    // Date-based queries using correct field names
    @Query("SELECT a FROM Account a WHERE a.createdAt BETWEEN :startDate AND :endDate")
    List<Account> findAccountsCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a FROM Account a WHERE a.updatedAt BETWEEN :startDate AND :endDate")
    List<Account> findAccountsUpdatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Recently created accounts
    @Query("SELECT a FROM Account a WHERE a.createdAt >= :sinceDate ORDER BY a.createdAt DESC")
    List<Account> findRecentlyCreatedAccounts(@Param("sinceDate") LocalDateTime sinceDate);
    
    // Advanced filtering
    @Query("SELECT a FROM Account a WHERE " +
           "(:userId IS NULL OR a.user.userId = :userId) AND " +
           "(:accountType IS NULL OR a.accountType = :accountType) AND " +
           "(:status IS NULL OR a.status = :status) AND " +
           "(:minBalance IS NULL OR a.balance >= :minBalance) AND " +
           "(:maxBalance IS NULL OR a.balance <= :maxBalance)")
    Page<Account> findAccountsWithFilters(@Param("userId") Long userId,
                                         @Param("accountType") AccountType accountType,
                                         @Param("status") AccountStatus status,
                                         @Param("minBalance") BigDecimal minBalance,
                                         @Param("maxBalance") BigDecimal maxBalance,
                                         Pageable pageable);
    
    // Account analytics
    @Query("SELECT a.accountType, COUNT(a) FROM Account a WHERE a.status = 'ACTIVE' GROUP BY a.accountType")
    List<Object[]> getActiveAccountCountByType();
    
    @Query("SELECT a.status, COUNT(a) FROM Account a GROUP BY a.status")
    List<Object[]> getAccountCountByStatus();
    
    @Query("SELECT AVG(a.balance) FROM Account a WHERE a.status = 'ACTIVE' AND a.accountType = :accountType")
    BigDecimal getAverageBalanceByAccountType(@Param("accountType") AccountType accountType);
}