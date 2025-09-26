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
    
    /**
     * Upload KYC document for user
     */
    KYCDocument uploadDocument(User user, DocumentType documentType, MultipartFile file, String description);
    
    /**
     * Upload document for specific account
     */
    KYCDocument uploadDocumentForAccount(Account account, DocumentType documentType, 
                                        MultipartFile file, String description);
    
    /**
     * Replace existing document
     */
    KYCDocument replaceDocument(Long documentId, MultipartFile newFile, User updatedBy);
    
    /**
     * Delete document
     */
    void deleteDocument(Long documentId, String reason, User deletedBy);
    
    /**
     * Download document
     */
    byte[] downloadDocument(Long documentId, User requestedBy);
    
    // ========== DOCUMENT VERIFICATION ==========
    
    /**
     * Verify document
     */
    KYCDocument verifyDocument(Long documentId, User verifiedBy, String comments);
    
    /**
     * Reject document
     */
    KYCDocument rejectDocument(Long documentId, String rejectionReason, User rejectedBy);
    
    /**
     * Request document resubmission
     */
    KYCDocument requestResubmission(Long documentId, String feedback, User requestedBy);
    
    /**
     * Bulk verify documents
     */
    List<KYCDocument> bulkVerifyDocuments(List<Long> documentIds, User verifiedBy, String comments);
    
    /**
     * Auto-verify documents using OCR/AI
     */
    KYCDocument autoVerifyDocument(Long documentId);
    
    // ========== DOCUMENT RETRIEVAL ==========
    
    /**
     * Get document by ID
     */
    KYCDocument getDocumentById(Long documentId);
    
    /**
     * Get user documents
     */
    List<KYCDocument> getUserDocuments(User user);
    
    /**
     * Get user documents with pagination
     */
    Page<KYCDocument> getUserDocuments(User user, Pageable pageable);
    
    /**
     * Get account documents
     */
    List<KYCDocument> getAccountDocuments(Account account);
    
    /**
     * Get documents by status
     */
    Page<KYCDocument> getDocumentsByStatus(DocumentStatus status, Pageable pageable);
    
    /**
     * Get documents by type
     */
    List<KYCDocument> getDocumentsByType(DocumentType documentType);
    
    /**
     * Get user documents by type and status
     */
    List<KYCDocument> getUserDocumentsByTypeAndStatus(User user, DocumentType documentType, DocumentStatus status);
    
    // ========== COMPLIANCE & VALIDATION ==========
    
    /**
     * Check KYC completeness for user
     */
    boolean isKYCComplete(User user);
    
    /**
     * Get KYC completion status
     */
    Map<String, Object> getKYCCompletionStatus(User user);
    
    /**
     * Get required documents for user
     */
    List<DocumentType> getRequiredDocuments(User user);
    
    /**
     * Get missing documents for user
     */
    List<DocumentType> getMissingDocuments(User user);
    
    /**
     * Validate document against requirements
     */
    boolean validateDocument(KYCDocument document);
    
    /**
     * Check document expiry
     */
    boolean isDocumentExpired(KYCDocument document);
    
    /**
     * Get documents expiring soon
     */
    List<KYCDocument> getDocumentsExpiringSoon(int daysAhead);
    
    // ========== DOCUMENT WORKFLOW ==========
    
    /**
     * Submit documents for verification
     */
    List<KYCDocument> submitDocumentsForVerification(User user, List<Long> documentIds);
    
    /**
     * Update document status
     */
    KYCDocument updateDocumentStatus(Long documentId, DocumentStatus newStatus, String comments, User updatedBy);
    
    /**
     * Flag document for review
     */
    KYCDocument flagDocumentForReview(Long documentId, String reason, User flaggedBy);
    
    /**
     * Approve user KYC based on documents
     */
    boolean approveUserKYC(User user, User approvedBy);
    
    // ========== DOCUMENT SEARCH & FILTERING ==========
    
    /**
     * Search documents by criteria
     */
    List<KYCDocument> searchDocuments(String searchTerm, DocumentType documentType, DocumentStatus status);
    
    /**
     * Get pending verification documents
     */
    List<KYCDocument> getPendingVerificationDocuments();
    
    /**
     * Get rejected documents requiring resubmission
     */
    List<KYCDocument> getRejectedDocuments();
    
    /**
     * Filter documents by verification date range
     */
    Page<KYCDocument> getDocumentsByVerificationDateRange(java.time.LocalDateTime startDate, 
                                                          java.time.LocalDateTime endDate, Pageable pageable);
    
    // ========== DOCUMENT ANALYTICS & REPORTING ==========
    
    /**
     * Get document verification statistics
     */
    Map<String, Object> getVerificationStatistics();
    
    /**
     * Get KYC completion rate
     */
    Map<String, Object> getKYCCompletionRate();
    
    /**
     * Get document processing time metrics
     */
    Map<String, Object> getProcessingTimeMetrics();
    
    /**
     * Get verifier performance metrics
     */
    Map<String, Object> getVerifierPerformanceMetrics(User verifier);
    
    /**
     * Generate compliance report
     */
    Map<String, Object> generateComplianceReport(java.time.LocalDate startDate, java.time.LocalDate endDate);
    
    // ========== SYSTEM INTEGRATION ==========
    
    /**
     * Integrate with external verification service
     */
    KYCDocument verifyWithExternalService(Long documentId, String serviceProvider);
    
    /**
     * Extract document data using OCR
     */
    Map<String, String> extractDocumentData(Long documentId);
    
    /**
     * Validate document against government database
     */
    boolean validateAgainstGovernmentDB(KYCDocument document);
    
    /**
     * Archive old documents
     */
    void archiveOldDocuments(int retentionMonths);
    
    // ========== NOTIFICATIONS & ALERTS ==========
    
    /**
     * Send document verification notification
     */
    void sendVerificationNotification(KYCDocument document);
    
    /**
     * Send expiry reminder notifications
     */
    void sendExpiryReminders();
    
    /**
     * Send KYC completion reminder
     */
    void sendKYCCompletionReminder(User user);
    
    /**
     * Alert compliance team of suspicious documents
     */
    void alertComplianceTeam(KYCDocument document, String reason);
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate file format and size
     */
    boolean validateFileFormat(MultipartFile file, DocumentType documentType);
    
    /**
     * Generate document reference number
     */
    String generateDocumentReference(DocumentType documentType);
    
    /**
     * Check if user can upload document type
     */
    boolean canUploadDocumentType(User user, DocumentType documentType);
    
    /**
     * Check if user can verify documents
     */
    boolean canVerifyDocuments(User user);
    
    /**
     * Get allowed file types for document type
     */
    List<String> getAllowedFileTypes(DocumentType documentType);
    
    /**
     * Get maximum file size for document type
     */
    long getMaxFileSize(DocumentType documentType);
}