package com.bank.online_web_bank.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.bank.online_web_bank.entity.LoanTransaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * LoanTransactionRepository - University Level Banking System
 * Manages loan transaction data access
 */
@Repository
public interface LoanTransactionRepository extends JpaRepository<LoanTransaction, Long> {
    
    // Basic transaction queries
    Optional<LoanTransaction> findByReferenceNumber(String referenceNumber);
    
    List<LoanTransaction> findByLoanId(Long loanId);
    
    List<LoanTransaction> findByLoanIdOrderByTransactionDateDesc(Long loanId);
    
    List<LoanTransaction> findByTransactionType(String transactionType);
    
    List<LoanTransaction> findByStatus(String status);
    
    // Loan-specific transaction queries
    @Query("SELECT lt FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.transactionType = :transactionType ORDER BY lt.transactionDate DESC")
    List<LoanTransaction> findByLoanIdAndType(@Param("loanId") Long loanId, @Param("transactionType") String transactionType);
    
    @Query("SELECT lt FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.transactionType = 'EMI_PAYMENT' ORDER BY lt.emiNumber ASC")
    List<LoanTransaction> findEmiPaymentsByLoanId(@Param("loanId") Long loanId);
    
    @Query("SELECT lt FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.transactionType = 'EMI_PAYMENT' AND lt.status = 'COMPLETED' ORDER BY lt.emiNumber DESC")
    List<LoanTransaction> findCompletedEmiPaymentsByLoanId(@Param("loanId") Long loanId);
    
    // EMI tracking queries
    Optional<LoanTransaction> findByLoanIdAndEmiNumber(Long loanId, Integer emiNumber);
    
    @Query("SELECT MAX(lt.emiNumber) FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.transactionType = 'EMI_PAYMENT' AND lt.status = 'COMPLETED'")
    Integer findLastPaidEmiNumber(@Param("loanId") Long loanId);
    
    @Query("SELECT COUNT(lt) FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.transactionType = 'EMI_PAYMENT' AND lt.status = 'COMPLETED'")
    Long countCompletedEmiPayments(@Param("loanId") Long loanId);
    
    // Financial summary queries
    @Query("SELECT SUM(lt.amount) FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.transactionType = 'EMI_PAYMENT' AND lt.status = 'COMPLETED'")
    BigDecimal getTotalEmiPaidByLoan(@Param("loanId") Long loanId);
    
    @Query("SELECT SUM(lt.principalComponent) FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.transactionType = 'EMI_PAYMENT' AND lt.status = 'COMPLETED'")
    BigDecimal getTotalPrincipalPaidByLoan(@Param("loanId") Long loanId);
    
    @Query("SELECT SUM(lt.interestComponent) FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.transactionType = 'EMI_PAYMENT' AND lt.status = 'COMPLETED'")
    BigDecimal getTotalInterestPaidByLoan(@Param("loanId") Long loanId);
    
    @Query("SELECT SUM(lt.penaltyAmount) FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.status = 'COMPLETED'")
    BigDecimal getTotalPenaltyByLoan(@Param("loanId") Long loanId);
    
    // Date range queries
    @Query("SELECT lt FROM LoanTransaction lt WHERE lt.transactionDate BETWEEN :startDate AND :endDate ORDER BY lt.transactionDate DESC")
    List<LoanTransaction> findTransactionsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT lt FROM LoanTransaction lt WHERE lt.loanId = :loanId AND lt.transactionDate BETWEEN :startDate AND :endDate ORDER BY lt.transactionDate DESC")
    List<LoanTransaction> findLoanTransactionsByDateRange(@Param("loanId") Long loanId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Payment method and status queries
    List<LoanTransaction> findByPaymentMethod(String paymentMethod);
    
    List<LoanTransaction> findByProcessedById(Long processedById);
    
    @Query("SELECT lt FROM LoanTransaction lt WHERE lt.status = 'PENDING' ORDER BY lt.transactionDate ASC")
    List<LoanTransaction> findPendingTransactions();
    
    @Query("SELECT lt FROM LoanTransaction lt WHERE lt.status = 'FAILED' ORDER BY lt.transactionDate DESC")
    List<LoanTransaction> findFailedTransactions();
    
    // Pagination support
    Page<LoanTransaction> findByLoanIdOrderByTransactionDateDesc(Long loanId, Pageable pageable);
    
    Page<LoanTransaction> findByTransactionTypeOrderByTransactionDateDesc(String transactionType, Pageable pageable);
    
    // Existence checks
    boolean existsByReferenceNumber(String referenceNumber);
    
    boolean existsByLoanIdAndEmiNumber(Long loanId, Integer emiNumber);
    
    // Analytics queries
    @Query("SELECT DATE(lt.transactionDate), COUNT(lt), SUM(lt.amount) FROM LoanTransaction lt WHERE lt.transactionType = 'EMI_PAYMENT' AND lt.status = 'COMPLETED' GROUP BY DATE(lt.transactionDate) ORDER BY DATE(lt.transactionDate) DESC")
    List<Object[]> getDailyEmiCollectionSummary();
    
    @Query("SELECT lt.paymentMethod, COUNT(lt), SUM(lt.amount) FROM LoanTransaction lt WHERE lt.status = 'COMPLETED' GROUP BY lt.paymentMethod")
    List<Object[]> getPaymentMethodSummary();
}