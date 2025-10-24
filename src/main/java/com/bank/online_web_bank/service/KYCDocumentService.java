package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.KYCDocument;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.DocumentType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface KYCDocumentService {
    
    // ========== DOCUMENT UPLOAD & MANAGEMENT ==========
    
    KYCDocument uploadDocument(User user, DocumentType documentType, MultipartFile file, String description);
    
    KYCDocument uploadDocumentForAccount(Account account, DocumentType documentType, 
                                        MultipartFile file, String description);

    KYCDocument replaceDocument(Long documentId, MultipartFile newFile, User updatedBy);
    
    KYCDocument updateDocument(KYCDocument document);
    
    void deleteDocument(Long documentId, String reason, User deletedBy);
    
    byte[] downloadDocument(Long documentId, User requestedBy);
    
    // ========== DOCUMENT VERIFICATION ==========
    
    KYCDocument verifyDocument(Long documentId, User verifiedBy, String comments);
    
    KYCDocument rejectDocument(Long documentId, String rejectionReason, User rejectedBy);
    
    KYCDocument requestResubmission(Long documentId, String feedback, User requestedBy);

    List<KYCDocument> bulkVerifyDocuments(List<Long> documentIds, User verifiedBy, String comments);

    KYCDocument autoVerifyDocument(Long documentId);
    
    // ========== DOCUMENT RETRIEVAL ==========
    
    KYCDocument getDocumentById(Long documentId);
    
    List<KYCDocument> getUserDocuments(User user);
    
    Page<KYCDocument> getUserDocuments(User user, Pageable pageable);

    List<KYCDocument> getAccountDocuments(Account account);
    
    Page<KYCDocument> getDocumentsByStatus(DocumentStatus status, Pageable pageable);
    
    List<KYCDocument> getDocumentsByType(DocumentType documentType);
    
    List<KYCDocument> getUserDocumentsByTypeAndStatus(User user, DocumentType documentType, DocumentStatus status);
    
    // ========== COMPLIANCE & VALIDATION ==========
    
    boolean isKYCComplete(User user);

    Map<String, Object> getKYCCompletionStatus(User user);

    List<DocumentType> getRequiredDocuments(User user);
    
    List<DocumentType> getMissingDocuments(User user);

    boolean validateDocument(KYCDocument document);

    boolean isDocumentExpired(KYCDocument document);

    List<KYCDocument> getDocumentsExpiringSoon(int daysAhead);
    
    // ========== DOCUMENT WORKFLOW ==========
    
    List<KYCDocument> submitDocumentsForVerification(User user, List<Long> documentIds);
    
    KYCDocument updateDocumentStatus(Long documentId, DocumentStatus newStatus, String comments, User updatedBy);

    KYCDocument flagDocumentForReview(Long documentId, String reason, User flaggedBy);

    boolean approveUserKYC(User user, User approvedBy);
    
    // ========== DOCUMENT SEARCH & FILTERING ==========
    
    List<KYCDocument> searchDocuments(String searchTerm, DocumentType documentType, DocumentStatus status);

    List<KYCDocument> getPendingVerificationDocuments();

    List<KYCDocument> getRejectedDocuments();

    Page<KYCDocument> getDocumentsByVerificationDateRange(java.time.LocalDateTime startDate, 
                                                          java.time.LocalDateTime endDate, Pageable pageable);
    
    // ========== DOCUMENT ANALYTICS & REPORTING ==========
    
    Map<String, Object> getVerificationStatistics();
    
    Map<String, Object> getKYCCompletionRate();
    
    Map<String, Object> getProcessingTimeMetrics();

    Map<String, Object> getVerifierPerformanceMetrics(User verifier);

    Map<String, Object> generateComplianceReport(java.time.LocalDate startDate, java.time.LocalDate endDate);
    
    // ========== SYSTEM INTEGRATION ==========
    
    KYCDocument verifyWithExternalService(Long documentId, String serviceProvider);
    
    Map<String, String> extractDocumentData(Long documentId);
    
    boolean validateAgainstGovernmentDB(KYCDocument document);

    void archiveOldDocuments(int retentionMonths);
    
    // ========== NOTIFICATIONS & ALERTS ==========

    void sendVerificationNotification(KYCDocument document);

    void sendExpiryReminders();
    
    void sendKYCCompletionReminder(User user);

    void alertComplianceTeam(KYCDocument document, String reason);
    
    // ========== UTILITY METHODS ==========

    boolean validateFileFormat(MultipartFile file, DocumentType documentType);

    String generateDocumentReference(DocumentType documentType);

    boolean canUploadDocumentType(User user, DocumentType documentType);
    
    boolean canVerifyDocuments(User user);

    List<String> getAllowedFileTypes(DocumentType documentType);
    
    long getMaxFileSize(DocumentType documentType);
}