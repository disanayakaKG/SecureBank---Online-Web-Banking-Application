package com.bank.online_web_bank.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.bank.online_web_bank.entity.Loan;
import com.bank.online_web_bank.enums.LoanStatus;
import com.bank.online_web_bank.enums.LoanType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * LoanRepository - University Level Banking System
 * Manages loan data access and queries
 */
@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    
    // Basic loan queries
    Optional<Loan> findByLoanNumber(String loanNumber);
    
    List<Loan> findByCustomerId(Long customerId);
    
    List<Loan> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    
    List<Loan> findByStatus(LoanStatus status);
    
    List<Loan> findByLoanType(LoanType loanType);
    
    // Customer-specific queries
    List<Loan> findByCustomerIdAndStatus(Long customerId, LoanStatus status);
    
    List<Loan> findByCustomerIdAndLoanType(Long customerId, LoanType loanType);
    
    List<Loan> findByCustomerIdAndStatusOrderByCreatedAtDesc(Long customerId, LoanStatus status);
    
    // Status-based queries for staff
    @Query("SELECT l FROM Loan l WHERE l.status = :status ORDER BY l.createdAt ASC")
    List<Loan> findByStatusOrderByCreatedAt(@Param("status") LoanStatus status);
    
    Page<Loan> findByStatusOrderByCreatedAtAsc(LoanStatus status, Pageable pageable);
    
    // Approval workflow queries
    @Query("SELECT l FROM Loan l WHERE l.status = 'PENDING' ORDER BY l.createdAt ASC")
    List<Loan> findPendingLoans();
    
    @Query("SELECT l FROM Loan l WHERE l.approvedById = :approvedById ORDER BY l.approvedAt DESC")
    List<Loan> findLoansByApprovedBy(@Param("approvedById") Long approvedById);
    
    // Active loan management
    @Query("SELECT l FROM Loan l WHERE l.status = 'ACTIVE' AND l.nextEmiDate <= :date")
    List<Loan> findLoansWithUpcomingEmi(@Param("date") LocalDate date);
    
    @Query("SELECT l FROM Loan l WHERE l.status = 'ACTIVE' AND l.nextEmiDate < :date")
    List<Loan> findOverdueLoans(@Param("date") LocalDate date);
    
    @Query("SELECT l FROM Loan l WHERE l.status = 'ACTIVE' AND l.remainingBalance > 0")
    List<Loan> findActiveLoansWithBalance();
    
    // Financial analytics
    @Query("SELECT SUM(l.principalAmount) FROM Loan l WHERE l.status = 'ACTIVE'")
    BigDecimal getTotalActiveLoanAmount();
    
    @Query("SELECT SUM(l.remainingBalance) FROM Loan l WHERE l.status = 'ACTIVE'")
    BigDecimal getTotalOutstandingAmount();
    
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = :status")
    Long countLoansByStatus(@Param("status") LoanStatus status);
    
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.loanType = :loanType AND l.status = 'ACTIVE'")
    Long countActiveLoansByType(@Param("loanType") LoanType loanType);
    
    // Loan type and product queries
    @Query("SELECT l FROM Loan l WHERE l.loanType = :loanType AND l.status = :status")
    List<Loan> findByLoanTypeAndStatus(@Param("loanType") LoanType loanType, @Param("status") LoanStatus status);
    
    @Query("SELECT l FROM Loan l WHERE l.loanProduct.productId = :productId")
    List<Loan> findByLoanProductId(@Param("productId") Long productId);
    
    // Search and filter queries
    @Query("SELECT l FROM Loan l WHERE l.customerId = :customerId AND l.principalAmount >= :minAmount AND l.principalAmount <= :maxAmount")
    List<Loan> findByCustomerAndAmountRange(@Param("customerId") Long customerId, 
                                           @Param("minAmount") BigDecimal minAmount, 
                                           @Param("maxAmount") BigDecimal maxAmount);
    
    @Query("SELECT l FROM Loan l WHERE l.loanNumber LIKE %:searchTerm% OR l.purpose LIKE %:searchTerm%")
    List<Loan> searchLoans(@Param("searchTerm") String searchTerm);
    
    // Date range queries
    @Query("SELECT l FROM Loan l WHERE l.createdAt BETWEEN :startDate AND :endDate")
    List<Loan> findLoansByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT l FROM Loan l WHERE l.disbursedAt BETWEEN :startDate AND :endDate")
    List<Loan> findDisbursedLoansByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // Existence checks
    boolean existsByLoanNumber(String loanNumber);
    
    boolean existsByCustomerIdAndStatus(Long customerId, LoanStatus status);
}