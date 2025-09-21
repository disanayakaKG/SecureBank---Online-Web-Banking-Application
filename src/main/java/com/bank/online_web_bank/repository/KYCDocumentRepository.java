package com.bank.online_web_bank.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.KYCDocument;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.DocumentType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface KYCDocumentRepository extends JpaRepository<KYCDocument, Long> {
    
    // Basic finder methods
    List<KYCDocument> findByUser(User user);
    Page<KYCDocument> findByUser(User user, Pageable pageable);
    List<KYCDocument> findByAccount(Account account);
    
    // Status-based queries
    List<KYCDocument> findByUserAndStatus(User user, DocumentStatus status);
    List<KYCDocument> findByStatus(DocumentStatus status);
    Page<KYCDocument> findByStatusOrderByCreatedAtAsc(DocumentStatus status, Pageable pageable);
    
    // Document type queries
    List<KYCDocument> findByUserAndDocumentType(User user, DocumentType documentType);
    Optional<KYCDocument> findByUserAndDocumentTypeAndStatus(User user, DocumentType documentType, DocumentStatus status);
    
    // Verification queries
    List<KYCDocument> findByVerifiedBy(User verifiedBy);
    
    // Fixed count method for approved identity documents
    @Query("SELECT COUNT(k) FROM KYCDocument k WHERE k.user = :user AND k.status = 'VERIFIED' AND k.documentType IN ('NATIONAL_ID', 'PASSPORT', 'DRIVING_LICENSE')")
    long countApprovedIdentityDocuments(@Param("user") User user);
    
    @Query("SELECT COUNT(k) FROM KYCDocument k WHERE k.user = :user AND k.status = :status")
    long countByUserAndStatus(@Param("user") User user, @Param("status") DocumentStatus status);
    
    // Document validation queries
    @Query("SELECT k FROM KYCDocument k WHERE k.user = :user AND k.documentType = :documentType AND k.status = 'VERIFIED'")
    List<KYCDocument> findVerifiedDocumentsByType(@Param("user") User user, @Param("documentType") DocumentType documentType);
    
    @Query("SELECT k FROM KYCDocument k WHERE k.documentExpiryDate < :expiryDate AND k.status = 'VERIFIED'")
    List<KYCDocument> findExpiredDocuments(@Param("expiryDate") LocalDateTime expiryDate);
    
    @Query("SELECT k FROM KYCDocument k WHERE k.documentExpiryDate BETWEEN :startDate AND :endDate AND k.status = 'VERIFIED'")
    List<KYCDocument> findExpiringDocuments(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Analytics queries
    @Query("SELECT k.documentType, COUNT(k) FROM KYCDocument k WHERE k.status = 'VERIFIED' GROUP BY k.documentType")
    List<Object[]> getVerifiedDocumentCountByType();
    
    @Query("SELECT k.status, COUNT(k) FROM KYCDocument k WHERE k.createdAt BETWEEN :startDate AND :endDate GROUP BY k.status")
    List<Object[]> getDocumentCountByStatus(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}