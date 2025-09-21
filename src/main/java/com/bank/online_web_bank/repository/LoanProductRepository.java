package com.bank.online_web_bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.bank.online_web_bank.entity.LoanProduct;
import com.bank.online_web_bank.enums.LoanType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * LoanProductRepository - University Level Banking System
 * Manages loan product data access
 */
@Repository
public interface LoanProductRepository extends JpaRepository<LoanProduct, Long> {
    
    // Basic product queries
    Optional<LoanProduct> findByProductCode(String productCode);
    
    List<LoanProduct> findByLoanType(LoanType loanType);
    
    List<LoanProduct> findByIsActive(Boolean isActive);
    
    List<LoanProduct> findByLoanTypeAndIsActive(LoanType loanType, Boolean isActive);
    
    // Active product queries
    @Query("SELECT lp FROM LoanProduct lp WHERE lp.isActive = true ORDER BY lp.loanType, lp.productName")
    List<LoanProduct> findAllActiveProducts();
    
    @Query("SELECT lp FROM LoanProduct lp WHERE lp.loanType = :loanType AND lp.isActive = true ORDER BY lp.currentInterestRate ASC")
    List<LoanProduct> findActiveProductsByType(@Param("loanType") LoanType loanType);
    
    // Interest rate queries
    @Query("SELECT lp FROM LoanProduct lp WHERE lp.currentInterestRate >= :minRate AND lp.currentInterestRate <= :maxRate AND lp.isActive = true")
    List<LoanProduct> findProductsByInterestRateRange(@Param("minRate") BigDecimal minRate, @Param("maxRate") BigDecimal maxRate);
    
    @Query("SELECT lp FROM LoanProduct lp WHERE lp.loanType = :loanType ORDER BY lp.currentInterestRate ASC")
    List<LoanProduct> findProductsByTypeOrderByRate(@Param("loanType") LoanType loanType);
    
    // Amount and tenure queries
    @Query("SELECT lp FROM LoanProduct lp WHERE lp.minAmount <= :amount AND lp.maxAmount >= :amount AND lp.isActive = true")
    List<LoanProduct> findProductsByAmountRange(@Param("amount") BigDecimal amount);
    
    @Query("SELECT lp FROM LoanProduct lp WHERE lp.minTenureMonths <= :tenure AND lp.maxTenureMonths >= :tenure AND lp.isActive = true")
    List<LoanProduct> findProductsByTenureRange(@Param("tenure") Integer tenure);
    
    @Query("SELECT lp FROM LoanProduct lp WHERE lp.minAmount <= :amount AND lp.maxAmount >= :amount AND lp.minTenureMonths <= :tenure AND lp.maxTenureMonths >= :tenure AND lp.isActive = true")
    List<LoanProduct> findEligibleProducts(@Param("amount") BigDecimal amount, @Param("tenure") Integer tenure);
    
    // Search and filter
    @Query("SELECT lp FROM LoanProduct lp WHERE lp.productName LIKE %:searchTerm% OR lp.description LIKE %:searchTerm%")
    List<LoanProduct> searchProducts(@Param("searchTerm") String searchTerm);
    
    // Statistics
    @Query("SELECT COUNT(lp) FROM LoanProduct lp WHERE lp.loanType = :loanType AND lp.isActive = true")
    Long countActiveProductsByType(@Param("loanType") LoanType loanType);
    
    @Query("SELECT AVG(lp.currentInterestRate) FROM LoanProduct lp WHERE lp.loanType = :loanType AND lp.isActive = true")
    BigDecimal getAverageInterestRateByType(@Param("loanType") LoanType loanType);
    
    // Existence checks
    boolean existsByProductCode(String productCode);
    
    boolean existsByLoanTypeAndIsActive(LoanType loanType, Boolean isActive);
}