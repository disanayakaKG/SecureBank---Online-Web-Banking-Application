package com.bank.online_web_bank.service.impl;


import com.bank.online_web_bank.entity.KYCDocument;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.DocumentType;
import com.bank.online_web_bank.exception.custom.DocumentNotFoundException;
import com.bank.online_web_bank.exception.custom.ValidationException;
import com.bank.online_web_bank.mapper.KYCDocumentMapper;
import com.bank.online_web_bank.repository.KYCDocumentRepository;
import com.bank.online_web_bank.service.KYCDocumentService;
import com.bank.online_web_bank.service.AuditLogService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class KYCDocumentServiceImpl implements KYCDocumentService {
    
    @Autowired
    private KYCDocumentRepository kycDocumentRepository;
    
    @Autowired
    private AuditLogService auditLogService;
    
    @Value("${app.file.upload-dir:uploads/kyc-documents}")
    private String uploadDir;
    
    // ========== DOCUMENT UPLOAD & MANAGEMENT ==========
    
    @Override
    public KYCDocument uploadDocument(User user, DocumentType documentType, MultipartFile file, String description) {
        try {
            // Validate input
            if (!validateFileFormat(file, documentType)) {
                throw new ValidationException("Invalid file format for document type: " + documentType);
            }
            
            // Simple file upload - generate unique file ID and save file
            String fileId = UUID.randomUUID().toString();
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(fileId + "_" + file.getOriginalFilename());
            Files.copy(file.getInputStream(), filePath);
            
            // Create KYC document record
            KYCDocument document = KYCDocument.builder()
                    .user(user)
                    .documentType(documentType)
                    .documentNumber(generateDocumentReference(documentType))
                    .fileName(file.getOriginalFilename())
                    .fileId(fileId)
                    .fileSize(file.getSize())
                    .mimeType(file.getContentType())
                    .description(description)
                    .status(DocumentStatus.PENDING)
                    .uploadedAt(LocalDateTime.now())
                    .build();
            
            KYCDocument savedDocument = kycDocumentRepository.save(document);
            
            // Log audit
            auditLogService.createAuditLog(user, "KYC_DOCUMENT_UPLOADED", 
                "Document uploaded: " + documentType + " - " + file.getOriginalFilename(), null);
            
            log.info("KYC document uploaded: {} for user: {}", documentType, user.getEmail());
            return savedDocument;
            
        } catch (Exception e) {
            log.error("Error uploading KYC document: {}", e.getMessage());
            throw new ValidationException("Failed to upload document: " + e.getMessage());
        }
    }
    
    @Override
    public KYCDocument uploadDocumentForAccount(Account account, DocumentType documentType, 
                                               MultipartFile file, String description) {
        return uploadDocument(account.getUser(), documentType, file, description);
    }
    
    @Override
    public KYCDocument replaceDocument(Long documentId, MultipartFile newFile, User updatedBy) {
        try {
            KYCDocument existingDocument = getDocumentById(documentId);
            
            // Validate permissions
            if (!canUserAccessDocument(existingDocument, updatedBy)) {
                throw new ValidationException("No permission to replace this document");
            }
            
            // Simple file upload - generate unique file ID and save file
            String newFileId = UUID.randomUUID().toString();
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(newFileId + "_" + newFile.getOriginalFilename());
            Files.copy(newFile.getInputStream(), filePath);
            
            // Update document record
            existingDocument.setFileName(newFile.getOriginalFilename());
            existingDocument.setFileId(newFileId);
            existingDocument.setFileSize(newFile.getSize());
            existingDocument.setMimeType(newFile.getContentType());
            existingDocument.setStatus(DocumentStatus.PENDING);
            existingDocument.setUpdatedAt(LocalDateTime.now());
            
            KYCDocument updatedDocument = kycDocumentRepository.save(existingDocument);
            
            // Log audit
            auditLogService.createAuditLog(updatedBy, "KYC_DOCUMENT_REPLACED", 
                "Document replaced: " + documentId, null);
            
            return updatedDocument;
            
        } catch (Exception e) {
            log.error("Error replacing document: {}", e.getMessage());
            throw new ValidationException("Failed to replace document: " + e.getMessage());
        }
    }
    
    @Override
    public KYCDocument updateDocument(KYCDocument document) {
        try {
            return kycDocumentRepository.save(document);
        } catch (Exception e) {
            log.error("Error updating document: {}", e.getMessage());
            throw new ValidationException("Failed to update document: " + e.getMessage());
        }
    }
    
    @Override
    public void deleteDocument(Long documentId, String reason, User deletedBy) {
        try {
            KYCDocument document = getDocumentById(documentId);
            
            // Validate permissions
            if (!canUserAccessDocument(document, deletedBy)) {
                throw new ValidationException("No permission to delete this document");
            }
            
            // Delete physical file from disk
            try {
                Path uploadPath = Paths.get(uploadDir);
                Path filePath = uploadPath.resolve(document.getFileId() + "_" + document.getFileName());
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                    log.info("Physical file deleted: {}", filePath);
                }
            } catch (Exception fileEx) {
                log.warn("Failed to delete physical file: {}", fileEx.getMessage());
            }
            
            // Log audit before deletion
            auditLogService.createAuditLog(deletedBy, "KYC_DOCUMENT_DELETED", 
                "Document deleted: " + documentId + " - Reason: " + reason, null);
            
            // Hard delete - permanently remove from database
            kycDocumentRepository.delete(document);
            
            log.info("KYC document hard deleted: {} by user: {}", documentId, deletedBy.getEmail());
            
        } catch (Exception e) {
            log.error("Error deleting document: {}", e.getMessage());
            throw new ValidationException("Failed to delete document: " + e.getMessage());
        }
    }
    
    @Override
    public byte[] downloadDocument(Long documentId, User requestedBy) {
        try {
            KYCDocument document = getDocumentById(documentId);
            
            // Validate permissions
            if (!canUserAccessDocument(document, requestedBy)) {
                throw new ValidationException("No permission to download this document");
            }
            
            // Simple file download - read file from disk
            Path uploadPath = Paths.get(uploadDir);
            Path filePath = uploadPath.resolve(document.getFileId() + "_" + document.getFileName());
            byte[] fileContent = Files.readAllBytes(filePath);
            
            // Log audit
            auditLogService.createAuditLog(requestedBy, "KYC_DOCUMENT_DOWNLOADED", 
                "Document downloaded: " + documentId, null);
            
            return fileContent;
            
        } catch (Exception e) {
            log.error("Error downloading document: {}", e.getMessage());
            throw new ValidationException("Failed to download document: " + e.getMessage());
        }
    }
    
    // ========== DOCUMENT VERIFICATION ==========
    
    @Override
    public KYCDocument verifyDocument(Long documentId, User verifiedBy, String comments) {
        try {
            KYCDocument document = getDocumentById(documentId);
            
            if (!canVerifyDocuments(verifiedBy)) {
                throw new ValidationException("User not authorized to verify documents");
            }
            
            document.setStatus(DocumentStatus.VERIFIED);
            document.setVerifiedBy(verifiedBy);
            document.setVerifiedAt(LocalDateTime.now());
            document.setVerificationComments(comments);
            document.setUpdatedAt(LocalDateTime.now());
            
            KYCDocument verifiedDocument = kycDocumentRepository.save(document);
            
            // Log audit
            auditLogService.createAuditLog(verifiedBy, "KYC_DOCUMENT_VERIFIED", 
                "Document verified: " + documentId + " - Comments: " + comments, null);
            
            // Send notification
            sendVerificationNotification(verifiedDocument);
            
            return verifiedDocument;
            
        } catch (Exception e) {
            log.error("Error verifying document: {}", e.getMessage());
            throw new ValidationException("Failed to verify document: " + e.getMessage());
        }
    }
    
    @Override
    public KYCDocument rejectDocument(Long documentId, String rejectionReason, User rejectedBy) {
        try {
            KYCDocument document = getDocumentById(documentId);
            
            if (!canVerifyDocuments(rejectedBy)) {
                throw new ValidationException("User not authorized to reject documents");
            }
            
            document.setStatus(DocumentStatus.REJECTED);
            document.setRejectedBy(rejectedBy);
            document.setRejectedAt(LocalDateTime.now());
            document.setRejectionReason(rejectionReason);
            document.setUpdatedAt(LocalDateTime.now());
            
            KYCDocument rejectedDocument = kycDocumentRepository.save(document);
            
            // Log audit
            auditLogService.createAuditLog(rejectedBy, "KYC_DOCUMENT_REJECTED", 
                "Document rejected: " + documentId + " - Reason: " + rejectionReason, null);
            
            return rejectedDocument;
            
        } catch (Exception e) {
            log.error("Error rejecting document: {}", e.getMessage());
            throw new ValidationException("Failed to reject document: " + e.getMessage());
        }
    }
    
    @Override
    public KYCDocument requestResubmission(Long documentId, String feedback, User requestedBy) {
        try {
            KYCDocument document = getDocumentById(documentId);
            
            document.setStatus(DocumentStatus.RESUBMISSION_REQUIRED);
            document.setRejectionReason(feedback);
            document.setUpdatedAt(LocalDateTime.now());
            
            KYCDocument updatedDocument = kycDocumentRepository.save(document);
            
            // Log audit
            auditLogService.createAuditLog(requestedBy, "KYC_DOCUMENT_RESUBMISSION_REQUESTED", 
                "Resubmission requested: " + documentId + " - Feedback: " + feedback, null);
            
            return updatedDocument;
            
        } catch (Exception e) {
            log.error("Error requesting resubmission: {}", e.getMessage());
            throw new ValidationException("Failed to request resubmission: " + e.getMessage());
        }
    }
    
    @Override
    public List<KYCDocument> bulkVerifyDocuments(List<Long> documentIds, User verifiedBy, String comments) {
        List<KYCDocument> verifiedDocuments = new ArrayList<>();
        
        for (Long documentId : documentIds) {
            try {
                KYCDocument verified = verifyDocument(documentId, verifiedBy, comments);
                verifiedDocuments.add(verified);
            } catch (Exception e) {
                log.warn("Failed to verify document {}: {}", documentId, e.getMessage());
            }
        }
        
        return verifiedDocuments;
    }
    
    @Override
    public KYCDocument autoVerifyDocument(Long documentId) {
        // Simple auto-verification based on document type and file format
        try {
            KYCDocument document = getDocumentById(documentId);
            
            // Basic auto-verification rules
            if (document.getFileSize() > 0 && document.getMimeType() != null) {
                if (document.getDocumentType() == DocumentType.PROFILE_PHOTO && 
                    document.getMimeType().startsWith("image/")) {
                    
                    document.setStatus(DocumentStatus.VERIFIED);
                    document.setVerifiedAt(LocalDateTime.now());
                    document.setVerificationComments("Auto-verified: Valid image file");
                    document.setUpdatedAt(LocalDateTime.now());
                    
                    return kycDocumentRepository.save(document);
                }
            }
            
            return document;
            
        } catch (Exception e) {
            log.error("Error in auto-verification: {}", e.getMessage());
            return getDocumentById(documentId);
        }
    }
    
    // ========== DOCUMENT RETRIEVAL ==========
    
    @Override
    public KYCDocument getDocumentById(Long documentId) {
        return kycDocumentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + documentId));
    }
    
    @Override
    public List<KYCDocument> getUserDocuments(User user) {
        return kycDocumentRepository.findByUserOrderByUploadedAtDesc(user);
    }
    
    @Override
    public Page<KYCDocument> getUserDocuments(User user, Pageable pageable) {
        return kycDocumentRepository.findByUserOrderByUploadedAtDesc(user, pageable);
    }
    
    @Override
    public List<KYCDocument> getAccountDocuments(Account account) {
        return getUserDocuments(account.getUser());
    }
    
    @Override
    public Page<KYCDocument> getDocumentsByStatus(DocumentStatus status, Pageable pageable) {
        return kycDocumentRepository.findByStatusOrderByUploadedAtDesc(status, pageable);
    }
    
    @Override
    public List<KYCDocument> getDocumentsByType(DocumentType documentType) {
        return kycDocumentRepository.findByDocumentTypeOrderByUploadedAtDesc(documentType);
    }
    
    @Override
    public List<KYCDocument> getUserDocumentsByTypeAndStatus(User user, DocumentType documentType, DocumentStatus status) {
        return kycDocumentRepository.findByUserAndDocumentTypeAndStatus(user, documentType, status);
    }
    
    // ========== COMPLIANCE & VALIDATION ==========
    
    @Override
    public boolean isKYCComplete(User user) {
        List<DocumentType> requiredDocs = getRequiredDocuments(user);
        List<DocumentType> verifiedDocs = getUserDocuments(user).stream()
                .filter(doc -> doc.getStatus() == DocumentStatus.VERIFIED)
                .map(KYCDocument::getDocumentType)
                .collect(Collectors.toList());
        
        return verifiedDocs.containsAll(requiredDocs);
    }
    
    @Override
    public Map<String, Object> getKYCCompletionStatus(User user) {
        Map<String, Object> status = new HashMap<>();
        
        List<DocumentType> required = getRequiredDocuments(user);
        List<DocumentType> missing = getMissingDocuments(user);
        List<KYCDocument> userDocs = getUserDocuments(user);
        
        long verifiedCount = userDocs.stream()
                .filter(doc -> doc.getStatus() == DocumentStatus.VERIFIED)
                .count();
        
        status.put("isComplete", isKYCComplete(user));
        status.put("requiredDocuments", required);
        status.put("missingDocuments", missing);
        status.put("totalRequired", required.size());
        status.put("verifiedCount", verifiedCount);
        status.put("completionPercentage", required.isEmpty() ? 100 : (verifiedCount * 100 / required.size()));
        status.put("userDocuments", userDocs.stream()
                .map(KYCDocumentMapper::toResponse)
                .collect(Collectors.toList()));
        
        return status;
    }
    
    @Override
    public List<DocumentType> getRequiredDocuments(User user) {
        // Basic required documents for Sri Lankan banking
        List<DocumentType> required = new ArrayList<>();
        required.add(DocumentType.NIC);
        required.add(DocumentType.PROOF_OF_ADDRESS);
        required.add(DocumentType.PROFILE_PHOTO);
        
        // Additional documents based on user role or account type
        if (user.isCustomer()) {
            required.add(DocumentType.BANK_STATEMENT);
        }
        
        return required;
    }
    
    @Override
    public List<DocumentType> getMissingDocuments(User user) {
        List<DocumentType> required = getRequiredDocuments(user);
        List<DocumentType> existing = getUserDocuments(user).stream()
                .filter(doc -> doc.getStatus() == DocumentStatus.VERIFIED)
                .map(KYCDocument::getDocumentType)
                .collect(Collectors.toList());
        
        return required.stream()
                .filter(type -> !existing.contains(type))
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean validateDocument(KYCDocument document) {
        if (document == null) return false;
        
        // Basic validation
        if (document.getFileId() == null || document.getFileName() == null) {
            return false;
        }
        
        // Check file size (max 10MB)
        if (document.getFileSize() > 10 * 1024 * 1024) {
            return false;
        }
        
        // Check file type based on document type
        return validateFileFormat(document.getMimeType(), document.getDocumentType());
    }
    
    @Override
    public boolean isDocumentExpired(KYCDocument document) {
        // Simple expiry check - documents are valid for 2 years
        if (document.getVerifiedAt() == null) return false;
        
        return document.getVerifiedAt().isBefore(LocalDateTime.now().minusYears(2));
    }
    
    @Override
    public List<KYCDocument> getDocumentsExpiringSoon(int daysAhead) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusYears(2).plusDays(daysAhead);
        return kycDocumentRepository.findDocumentsExpiringSoon(cutoffDate);
    }
    
    // ========== DOCUMENT WORKFLOW ==========
    
    @Override
    public List<KYCDocument> submitDocumentsForVerification(User user, List<Long> documentIds) {
        List<KYCDocument> submitted = new ArrayList<>();
        
        for (Long documentId : documentIds) {
            try {
                KYCDocument document = getDocumentById(documentId);
                
                if (document.getUser().getUserId().equals(user.getUserId()) && 
                    document.getStatus() == DocumentStatus.PENDING) {
                    
                    document.setStatus(DocumentStatus.SUBMITTED);
                    document.setUpdatedAt(LocalDateTime.now());
                    
                    submitted.add(kycDocumentRepository.save(document));
                }
            } catch (Exception e) {
                log.warn("Failed to submit document {}: {}", documentId, e.getMessage());
            }
        }
        
        return submitted;
    }
    
    @Override
    public KYCDocument updateDocumentStatus(Long documentId, DocumentStatus newStatus, String comments, User updatedBy) {
        KYCDocument document = getDocumentById(documentId);
        
        document.setStatus(newStatus);
        document.setVerificationComments(comments);
        document.setUpdatedAt(LocalDateTime.now());
        
        if (newStatus == DocumentStatus.VERIFIED) {
            document.setVerifiedBy(updatedBy);
            document.setVerifiedAt(LocalDateTime.now());
        }
        
        return kycDocumentRepository.save(document);
    }
    
    @Override
    public KYCDocument flagDocumentForReview(Long documentId, String reason, User flaggedBy) {
        KYCDocument document = getDocumentById(documentId);
        
        document.setStatus(DocumentStatus.FLAGGED);
        document.setRejectionReason(reason);
        document.setUpdatedAt(LocalDateTime.now());
        
        return kycDocumentRepository.save(document);
    }
    
    @Override
    public boolean approveUserKYC(User user, User approvedBy) {
        if (isKYCComplete(user)) {
            // Update user status or create approval record
            auditLogService.createAuditLog(approvedBy, "KYC_APPROVED", 
                "KYC approved for user: " + user.getEmail(), null);
            return true;
        }
        return false;
    }
    
    // ========== UTILITY METHODS ==========
    
    @Override
    public boolean validateFileFormat(MultipartFile file, DocumentType documentType) {
        if (file == null || documentType == null) return false;
        
        String mimeType = file.getContentType();
        return validateFileFormat(mimeType, documentType);
    }
    
    private boolean validateFileFormat(String mimeType, DocumentType documentType) {
        if (mimeType == null) return false;
        
        List<String> allowedTypes = getAllowedFileTypes(documentType);
        return allowedTypes.contains(mimeType);
    }
    
    @Override
    public String generateDocumentReference(DocumentType documentType) {
        String prefix = "KYC" + documentType.name().substring(0, 2);
        long timestamp = System.currentTimeMillis();
        return prefix + timestamp;
    }
    
    @Override
    public boolean canUploadDocumentType(User user, DocumentType documentType) {
        // All customers can upload required document types
        if (user.isCustomer()) {
            return getRequiredDocuments(user).contains(documentType);
        }
        
        // Staff can upload any document type
        return user.isStaff();
    }
    
    @Override
    public boolean canVerifyDocuments(User user) {
        return user.getRole().canProvideSupport() || user.getRole().canManageStaff();
    }
    
    @Override
    public List<String> getAllowedFileTypes(DocumentType documentType) {
        switch (documentType) {
            case PROFILE_PHOTO:
            case SIGNATURE:
                return Arrays.asList("image/jpeg", "image/png", "image/gif");
            case NIC:
            case PASSPORT:
            case DRIVING_LICENSE:
            case PROOF_OF_ADDRESS:
            case BANK_STATEMENT:
            case SALARY_CERTIFICATE:
            case EMPLOYMENT_LETTER:
            case BUSINESS_REGISTRATION:
            case TAX_RETURN:
            case OTHER:
                return Arrays.asList("application/pdf", "image/jpeg", "image/png");
            default:
                return Arrays.asList("application/pdf", "image/jpeg", "image/png", "image/gif");
        }
    }
    
    @Override
    public long getMaxFileSize(DocumentType documentType) {
        switch (documentType) {
            case PROFILE_PHOTO:
                return 2 * 1024 * 1024; // 2MB for photos
            default:
                return 10 * 1024 * 1024; // 10MB for documents
        }
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private boolean canUserAccessDocument(KYCDocument document, User user) {
        // Document owner can access
        if (document.getUser().getUserId().equals(user.getUserId())) {
            return true;
        }
        
        // Staff can access all documents
        return user.isStaff();
    }
    
    // ========== NOTIFICATION STUBS ==========
    
    @Override
    public void sendVerificationNotification(KYCDocument document) {
        log.info("Verification notification sent for document: {}", document.getDocumentNumber());
    }
    
    @Override
    public void sendExpiryReminders() {
        List<KYCDocument> expiring = getDocumentsExpiringSoon(30);
        log.info("Expiry reminders sent for {} documents", expiring.size());
    }
    
    @Override
    public void sendKYCCompletionReminder(User user) {
        log.info("KYC completion reminder sent to: {}", user.getEmail());
    }
    
    @Override
    public void alertComplianceTeam(KYCDocument document, String reason) {
        log.warn("Compliance alert for document {}: {}", document.getDocumentNumber(), reason);
    }
    
    // ========== SIMPLIFIED STUBS FOR REMAINING METHODS ==========
    
    @Override public List<KYCDocument> searchDocuments(String searchTerm, DocumentType documentType, DocumentStatus status) { return new ArrayList<>(); }
    @Override public List<KYCDocument> getPendingVerificationDocuments() { return kycDocumentRepository.findByStatus(DocumentStatus.PENDING); }
    @Override public List<KYCDocument> getRejectedDocuments() { return kycDocumentRepository.findByStatus(DocumentStatus.REJECTED); }
    @Override public Page<KYCDocument> getDocumentsByVerificationDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) { return Page.empty(); }
    
    @Override public Map<String, Object> getVerificationStatistics() { return new HashMap<>(); }
    @Override public Map<String, Object> getKYCCompletionRate() { return new HashMap<>(); }
    @Override public Map<String, Object> getProcessingTimeMetrics() { return new HashMap<>(); }
    @Override public Map<String, Object> getVerifierPerformanceMetrics(User verifier) { return new HashMap<>(); }
    @Override public Map<String, Object> generateComplianceReport(java.time.LocalDate startDate, java.time.LocalDate endDate) { return new HashMap<>(); }
    
    @Override public KYCDocument verifyWithExternalService(Long documentId, String serviceProvider) { return getDocumentById(documentId); }
    @Override public Map<String, String> extractDocumentData(Long documentId) { return new HashMap<>(); }
    @Override public boolean validateAgainstGovernmentDB(KYCDocument document) { return true; }
    @Override public void archiveOldDocuments(int retentionMonths) {}
}
