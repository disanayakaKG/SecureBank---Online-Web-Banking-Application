package com.bank.online_web_bank.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.Beneficiary;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.BeneficiaryStatus;
import com.bank.online_web_bank.enums.BeneficiaryType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * BeneficiaryRepository - For managing beneficiary operations
 * Following your existing banking system patterns
 */
@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    
    // Basic finder methods
    Optional<Beneficiary> findByUserAndBeneficiaryAccountNumber(User user, String beneficiaryAccountNumber);
    
    // User-specific queries
    List<Beneficiary> findByUser(User user);
    Page<Beneficiary> findByUser(User user, Pageable pageable);
    List<Beneficiary> findByUserOrderByBeneficiaryNameAsc(User user);
    
    // Status-based queries
    List<Beneficiary> findByUserAndStatus(User user, BeneficiaryStatus status);
    Page<Beneficiary> findByUserAndStatus(User user, BeneficiaryStatus status, Pageable pageable);
    List<Beneficiary> findByUserAndStatusOrderByBeneficiaryNameAsc(User user, BeneficiaryStatus status);
    
    // Active beneficiaries (most commonly used)
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.status = 'ACTIVE' ORDER BY b.beneficiaryName ASC")
    List<Beneficiary> findActiveByUser(@Param("user") User user);
    
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.status = 'ACTIVE'")
    Page<Beneficiary> findActiveByUser(@Param("user") User user, Pageable pageable);
    
    // Type-based queries
    List<Beneficiary> findByUserAndBeneficiaryType(User user, BeneficiaryType beneficiaryType);
    Page<Beneficiary> findByUserAndBeneficiaryTypeAndStatus(User user, BeneficiaryType beneficiaryType, BeneficiaryStatus status, Pageable pageable);
    
    // Search queries
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND " +
           "(LOWER(b.beneficiaryName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.nickname) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "b.beneficiaryAccountNumber LIKE CONCAT('%', :searchTerm, '%') OR " +
           "LOWER(b.bankName) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Beneficiary> searchBeneficiaries(@Param("user") User user, @Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.status = 'ACTIVE' AND " +
           "(LOWER(b.beneficiaryName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.nickname) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "b.beneficiaryAccountNumber LIKE CONCAT('%', :searchTerm, '%'))")
    List<Beneficiary> searchActiveBeneficiaries(@Param("user") User user, @Param("searchTerm") String searchTerm);
    
    // Account number validation
    boolean existsByUserAndBeneficiaryAccountNumber(User user, String beneficiaryAccountNumber);
    boolean existsByUserAndBeneficiaryAccountNumberAndBeneficiaryIdNot(User user, String beneficiaryAccountNumber, Long beneficiaryId);
    
    // Bank-specific queries
    List<Beneficiary> findByUserAndBankNameIgnoreCase(User user, String bankName);
    Page<Beneficiary> findByUserAndBankNameContainingIgnoreCase(User user, String bankName, Pageable pageable);
    
    // Frequently used beneficiaries
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.status = 'ACTIVE' AND b.lastUsedAt IS NOT NULL ORDER BY b.lastUsedAt DESC")
    List<Beneficiary> findRecentlyUsedByUser(@Param("user") User user, Pageable pageable);
    
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.status = 'ACTIVE' ORDER BY " +
           "CASE WHEN b.lastUsedAt IS NULL THEN 1 ELSE 0 END, b.lastUsedAt DESC, b.beneficiaryName ASC")
    List<Beneficiary> findByUserOrderByUsageAndName(@Param("user") User user);
    
    // Statistics and analytics
    @Query("SELECT COUNT(b) FROM Beneficiary b WHERE b.user = :user AND b.status = :status")
    Long countByUserAndStatus(@Param("user") User user, @Param("status") BeneficiaryStatus status);
    
    @Query("SELECT b.beneficiaryType, COUNT(b) FROM Beneficiary b WHERE b.user = :user GROUP BY b.beneficiaryType")
    List<Object[]> getBeneficiaryCountByType(@Param("user") User user);
    
    @Query("SELECT b.bankName, COUNT(b) FROM Beneficiary b WHERE b.user = :user AND b.status = 'ACTIVE' GROUP BY b.bankName ORDER BY COUNT(b) DESC")
    List<Object[]> getTopBanksByBeneficiaryCount(@Param("user") User user);
    
    // Pending verification queries
    @Query("SELECT b FROM Beneficiary b WHERE b.status = 'PENDING_VERIFICATION' ORDER BY b.createdAt ASC")
    List<Beneficiary> findPendingVerification();
    
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.status = 'PENDING_VERIFICATION'")
    List<Beneficiary> findPendingVerificationByUser(@Param("user") User user);
    
    // Time-based queries
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.createdAt BETWEEN :startDate AND :endDate")
    List<Beneficiary> findByUserAndCreatedAtBetween(@Param("user") User user, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.lastUsedAt BETWEEN :startDate AND :endDate")
    List<Beneficiary> findByUserAndLastUsedAtBetween(@Param("user") User user, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Unused beneficiaries (for cleanup suggestions)
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.status = 'ACTIVE' AND " +
           "(b.lastUsedAt IS NULL OR b.lastUsedAt < :cutoffDate)")
    List<Beneficiary> findUnusedBeneficiaries(@Param("user") User user, @Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Advanced filtering
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND " +
           "(:status IS NULL OR b.status = :status) AND " +
           "(:type IS NULL OR b.beneficiaryType = :type) AND " +
           "(:bankName IS NULL OR LOWER(b.bankName) LIKE LOWER(CONCAT('%', :bankName, '%'))) AND " +
           "(:searchTerm IS NULL OR " +
           " LOWER(b.beneficiaryName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           " LOWER(b.nickname) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           " b.beneficiaryAccountNumber LIKE CONCAT('%', :searchTerm, '%'))")
    Page<Beneficiary> findWithFilters(@Param("user") User user,
                                     @Param("status") BeneficiaryStatus status,
                                     @Param("type") BeneficiaryType type,
                                     @Param("bankName") String bankName,
                                     @Param("searchTerm") String searchTerm,
                                     Pageable pageable);
    
    // Validation queries
    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Beneficiary b WHERE " +
           "b.user = :user AND b.beneficiaryAccountNumber = :accountNumber AND b.bankName = :bankName")
    boolean existsByUserAndAccountAndBank(@Param("user") User user, 
                                         @Param("accountNumber") String accountNumber, 
                                         @Param("bankName") String bankName);
    
    // Nickname management
    Optional<Beneficiary> findByUserAndNicknameIgnoreCase(User user, String nickname);
    boolean existsByUserAndNicknameIgnoreCaseAndBeneficiaryIdNot(User user, String nickname, Long beneficiaryId);
    
    // Bulk operations support
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND b.beneficiaryId IN :beneficiaryIds")
    List<Beneficiary> findByUserAndBeneficiaryIdIn(@Param("user") User user, @Param("beneficiaryIds") List<Long> beneficiaryIds);
    
    // External bank transfers
    @Query("SELECT DISTINCT b.bankName FROM Beneficiary b WHERE b.user = :user AND b.beneficiaryType = 'EXTERNAL' AND b.status = 'ACTIVE' ORDER BY b.bankName")
    List<String> findDistinctExternalBanksByUser(@Param("user") User user);

       // Additional query methods
       List<Beneficiary> findByUserOrderByCreatedAtDesc(User user);

       List<Beneficiary> findByUserAndBeneficiaryTypeOrderByBeneficiaryNameAsc(User user, BeneficiaryType type);

       Page<Beneficiary> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

       @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND " +
              "(LOWER(b.beneficiaryName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
              "LOWER(b.nickname) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
              "b.beneficiaryAccountNumber LIKE CONCAT('%', :searchTerm, '%')) " +
              "ORDER BY b.beneficiaryName ASC")
       List<Beneficiary> findByUserAndSearch(@Param("user") User user, @Param("searchTerm") String searchTerm);

       List<Beneficiary> findByUserAndLastUsedAtIsNotNullOrderByLastUsedAtDesc(User user);

       List<Beneficiary> findByUserAndBankNameContainingIgnoreCaseAndStatusOrderByBeneficiaryNameAsc(User user,
                     String bankName, BeneficiaryStatus status);

       long countByUser(User user);
}
