package com.bank.online_web_bank.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.KYCDocument;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.DocumentType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface KYCDocumentRepository extends JpaRepository<KYCDocument, Long> {
    
    // Document lookup
    Optional<KYCDocument> findByDocumentNumber(String documentNumber);
    boolean existsByDocumentNumber(String documentNumber);
    
    // User-based queries
    List<KYCDocument> findByUserOrderByUploadedAtDesc(User user);
    Page<KYCDocument> findByUserOrderByUploadedAtDesc(User user, Pageable pageable);
    
    // Status-based queries
    List<KYCDocument> findByStatus(DocumentStatus status);
    Page<KYCDocument> findByStatusOrderByUploadedAtDesc(DocumentStatus status, Pageable pageable);
    
    // Document type queries
    List<KYCDocument> findByDocumentTypeOrderByUploadedAtDesc(DocumentType documentType);
    
    // Combined queries
    List<KYCDocument> findByUserAndDocumentType(User user, DocumentType documentType);
    List<KYCDocument> findByUserAndStatus(User user, DocumentStatus status);
    List<KYCDocument> findByUserAndDocumentTypeAndStatus(User user, DocumentType documentType, DocumentStatus status);
    
    // Expiry tracking
    @Query("SELECT d FROM KYCDocument d WHERE d.expiryDate IS NOT NULL AND d.expiryDate <= :cutoffDate AND d.status = 'VERIFIED'")
    List<KYCDocument> findDocumentsExpiringSoon(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Verification workflow
    List<KYCDocument> findByVerifiedBy(User verifiedBy);
    List<KYCDocument> findByRejectedBy(User rejectedBy);
    
    // Date range queries
    @Query("SELECT d FROM KYCDocument d WHERE d.uploadedAt BETWEEN :startDate AND :endDate ORDER BY d.uploadedAt DESC")
    List<KYCDocument> findByUploadDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.verifiedAt BETWEEN :startDate AND :endDate ORDER BY d.verifiedAt DESC")
    List<KYCDocument> findByVerificationDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Statistics
    long countByStatus(DocumentStatus status);
    long countByDocumentType(DocumentType documentType);
    long countByUser(User user);
    long countByUserAndStatus(User user, DocumentStatus status);
    
    // Search functionality
    @Query("SELECT d FROM KYCDocument d WHERE " +
           "(LOWER(d.fileName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(d.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(d.documentNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY d.uploadedAt DESC")
    List<KYCDocument> searchDocuments(@Param("searchTerm") String searchTerm);
}