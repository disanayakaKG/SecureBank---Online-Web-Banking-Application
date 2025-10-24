package com.bank.online_web_bank.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.TransactionStatus;
import com.bank.online_web_bank.enums.TransactionType;

import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    // Transaction identification (your existing method)
    Optional<Transaction> findByTransactionReference(String transactionReference);
    
    boolean existsByTransactionReference(String transactionReference);
    
    // Account-based queries (your existing methods enhanced)
    @Query("SELECT t FROM Transaction t WHERE t.fromAccount = :account OR t.toAccount = :account ORDER BY t.createdAt DESC")
    Page<Transaction> findAccountTransactions(@Param("account") Account account, Pageable pageable);
    
    List<Transaction> findByFromAccountOrderByCreatedAtDesc(Account fromAccount);
    
    List<Transaction> findByToAccountOrderByCreatedAtDesc(Account toAccount);
    
    // User-based queries (your existing method enhanced)
    @Query("SELECT t FROM Transaction t WHERE (t.fromAccount.user.id = :userId OR t.toAccount.user.id = :userId) ORDER BY t.createdAt DESC")
    Page<Transaction> findUserTransactions(@Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.initiatedBy = :user ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsInitiatedBy(@Param("user") User user);
    
    // Status-based queries (your existing methods)
    List<Transaction> findByStatusOrderByCreatedAtAsc(TransactionStatus status);
    
    Page<Transaction> findByStatusOrderByCreatedAtAsc(TransactionStatus status, Pageable pageable);
    
    // Transaction type filtering
    List<Transaction> findByTransactionTypeOrderByCreatedAtDesc(TransactionType transactionType);
    
    List<Transaction> findByTransactionTypeAndStatusOrderByCreatedAtDesc(TransactionType transactionType, TransactionStatus status);
    
    @Query("SELECT t FROM Transaction t WHERE (t.fromAccount = :account OR t.toAccount = :account) AND t.transactionType = :transactionType ORDER BY t.createdAt DESC")
    List<Transaction> findAccountTransactionsByType(@Param("account") Account account, @Param("transactionType") TransactionType transactionType);
    
    // Date range queries (enhanced)
    @Query("SELECT t FROM Transaction t WHERE t.createdAt BETWEEN :startDate AND :endDate ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.processedAt BETWEEN :startDate AND :endDate ORDER BY t.processedAt DESC")
    List<Transaction> findProcessedTransactionsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = :status AND t.createdAt BETWEEN :startDate AND :endDate ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsByStatusAndDateRange(@Param("status") TransactionStatus status, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Amount-based queries
    List<Transaction> findByAmountGreaterThanEqualAndStatusOrderByAmountDesc(BigDecimal amount, TransactionStatus status);
    
    List<Transaction> findByAmountBetweenAndStatusOrderByCreatedAtDesc(BigDecimal minAmount, BigDecimal maxAmount, TransactionStatus status);
    
    // High-value transactions (for approval workflow)
    @Query("SELECT t FROM Transaction t WHERE t.amount >= :threshold AND t.status = :status ORDER BY t.createdAt ASC")
    List<Transaction> findHighValueTransactions(@Param("threshold") BigDecimal threshold, @Param("status") TransactionStatus status);
    
    // Pending approvals
    List<Transaction> findByStatusAndApprovedByIsNullOrderByCreatedAtAsc(TransactionStatus status);
    
    List<Transaction> findByApprovedByOrderByCreatedAtDesc(User approvedBy);
    
    // Staff processing queries
    List<Transaction> findByProcessedByOrderByProcessedAtDesc(User processedBy);
    
    @Query("SELECT t FROM Transaction t WHERE t.initiatedBy.id = :userId AND t.status = :status ORDER BY t.createdAt DESC")
    Page<Transaction> findByInitiatedByAndStatusOrderByCreatedAtDesc(@Param("userId") Long userId, @Param("status") TransactionStatus status, Pageable pageable);
    
    // Transfer-specific queries
    @Query("SELECT t FROM Transaction t WHERE t.transactionType = 'TRANSFER' AND (t.fromAccount = :account OR t.toAccount = :account) ORDER BY t.createdAt DESC")
    List<Transaction> findAccountTransfers(@Param("account") Account account);
    
    @Query("SELECT t FROM Transaction t WHERE t.transactionType = 'TRANSFER' AND t.fromAccount = :fromAccount AND t.toAccount = :toAccount ORDER BY t.createdAt DESC")
    List<Transaction> findTransfersBetweenAccounts(@Param("fromAccount") Account fromAccount, @Param("toAccount") Account toAccount);
    
    // External transfers
    List<Transaction> findByBeneficiaryAccountIsNotNullOrderByCreatedAtDesc();
    
    List<Transaction> findByBeneficiaryBankContainingIgnoreCaseOrderByCreatedAtDesc(String bankName);
    
    // Channel-based queries
    List<Transaction> findByTransactionChannelOrderByCreatedAtDesc(String transactionChannel);
    
    // Daily usage queries
    @Query("SELECT t FROM Transaction t WHERE t.initiatedBy.userId = :userId AND t.createdAt BETWEEN :startDate AND :endDate AND t.status IN :statuses")
    List<Transaction> findByInitiatedByUserIdAndCreatedAtBetweenAndStatusIn(@Param("userId") Long userId, 
                                                                           @Param("startDate") LocalDateTime startDate,
                                                                           @Param("endDate") LocalDateTime endDate,
                                                                           @Param("statuses") List<TransactionStatus> statuses);
    
    @Query("SELECT t FROM Transaction t WHERE t.transactionChannel = :channel AND t.createdAt BETWEEN :startDate AND :endDate ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsByChannelAndDateRange(@Param("channel") String channel, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Failed transactions analysis
    List<Transaction> findByStatusAndRemarksIsNotNullOrderByCreatedAtDesc(TransactionStatus status);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = 'FAILED' AND t.createdAt BETWEEN :startDate AND :endDate ORDER BY t.createdAt DESC")
    List<Transaction> findFailedTransactionsInPeriod(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Reversal tracking
    List<Transaction> findByIsReversalOrderByCreatedAtDesc(Boolean isReversal);
    
    List<Transaction> findByOriginalTransactionOrderByCreatedAtDesc(Transaction originalTransaction);
    
    @Query("SELECT t FROM Transaction t WHERE t.isReversal = false AND t.status = 'COMPLETED' AND t.createdAt >= :cutoffDate ORDER BY t.createdAt DESC")
    List<Transaction> findReversibleTransactions(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Search functionality
    @Query("SELECT t FROM Transaction t WHERE " +
           "(LOWER(t.transactionReference) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.fromAccount.accountNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.toAccount.accountNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.beneficiaryName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY t.createdAt DESC")
    List<Transaction> findBySearchTerm(@Param("searchTerm") String searchTerm);
    
    // Financial statistics
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.status = 'COMPLETED' AND t.transactionType = :transactionType AND t.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalAmountByTypeAndPeriod(@Param("transactionType") TransactionType transactionType, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(t.totalAmount) FROM Transaction t WHERE t.fromAccount = :account AND t.status = 'COMPLETED' AND t.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalDebitsByAccountAndPeriod(@Param("account") Account account, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.toAccount = :account AND t.status = 'COMPLETED' AND t.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalCreditsByAccountAndPeriod(@Param("account") Account account, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Fee analysis
    @Query("SELECT SUM(t.transactionFee + t.serviceCharge) FROM Transaction t WHERE t.status = 'COMPLETED' AND t.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalFeesCollected(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Performance metrics
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    long countTransactionsInPeriod(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'COMPLETED' AND t.createdAt BETWEEN :startDate AND :endDate")
    long countCompletedTransactionsInPeriod(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT AVG(TIMESTAMPDIFF(SECOND, t.createdAt, t.processedAt)) FROM Transaction t WHERE t.processedAt IS NOT NULL")
    Double getAverageProcessingTimeSeconds();
    
    // Daily/Monthly reporting
    @Query("SELECT t FROM Transaction t WHERE DATE(t.createdAt) = :date ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsByDate(@Param("date") String date);
    
    @Query("SELECT t FROM Transaction t WHERE YEAR(t.createdAt) = :year AND MONTH(t.createdAt) = :month ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsByMonth(@Param("year") int year, @Param("month") int month);
    
    // Recent transactions for dashboard
    List<Transaction> findTop10ByOrderByCreatedAtDesc();
    
    List<Transaction> findTop5ByStatusOrderByCreatedAtAsc(TransactionStatus status);
    
    // Counting and statistics
    long countByStatus(TransactionStatus status);
    
    long countByTransactionType(TransactionType transactionType);
    
    long countByTransactionChannel(String transactionChannel);
    
    // IP-based fraud detection
    List<Transaction> findByIpAddressAndCreatedAtBetweenOrderByCreatedAtDesc(String ipAddress, LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.fromAccount.user = :user AND t.createdAt >= :sinceDate")
    long countUserTransactionsSince(@Param("user") User user, @Param("sinceDate") LocalDateTime sinceDate);
    
    // Administrative queries
    List<Transaction> findAllByOrderByCreatedAtDesc();
    
    // Balance verification support
    @Query("SELECT t FROM Transaction t WHERE (t.fromAccount = :account OR t.toAccount = :account) AND t.status = 'COMPLETED' ORDER BY t.processedAt ASC")
    List<Transaction> findAccountTransactionsForBalanceCheck(@Param("account") Account account);

    Page<Transaction> findByFromAccountOrToAccount(Account fromAccount, Account toAccount, Pageable pageable);

    Page<Transaction> findByInitiatedByOrderByCreatedAtDesc(User user, Pageable pageable);

    @Query("SELECT t FROM Transaction t LEFT JOIN t.toAccount ta WHERE (t.fromAccount.user.id = :userId OR ta.user.id = :userId OR t.initiatedBy.id = :userId) ORDER BY t.createdAt DESC")
    Page<Transaction> findTransactionsByUserId(@Param("userId") Long userId, Pageable pageable);

    // Additional methods for new service implementations
    @Query("SELECT t FROM Transaction t WHERE (t.fromAccount = :account OR t.toAccount = :account) AND t.transactionType = :type ORDER BY t.createdAt DESC")
    List<Transaction> findByAccountAndTypeOrderByCreatedAtDesc(@Param("account") Account account, @Param("type") TransactionType type);
    
    @Query("SELECT t FROM Transaction t LEFT JOIN t.toAccount ta WHERE (t.fromAccount.user = :user OR ta.user = :user OR t.initiatedBy = :user) ORDER BY t.createdAt DESC")
    List<Transaction> findByUserOrderByCreatedAtDesc(@Param("user") User user);
    
    @Query("SELECT t FROM Transaction t LEFT JOIN t.toAccount ta WHERE ((t.fromAccount.user = :user OR ta.user = :user OR t.initiatedBy = :user) AND t.createdAt BETWEEN :startDate AND :endDate) ORDER BY t.createdAt DESC")
    List<Transaction> findByUserTransactionsInPeriod(@Param("user") User user, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
