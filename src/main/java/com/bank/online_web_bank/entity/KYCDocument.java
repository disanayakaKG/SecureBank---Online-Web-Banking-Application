package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.DocumentType;

import java.time.LocalDateTime;

/**
 * KYCDocument Entity - Following your existing business logic
 * 
 * Handles document upload and verification process
 * Based on your existing KYC operations in AccountService
 */
@Entity
@Table(name = "kyc_documents", 
       indexes = {
           @Index(name = "idx_user_id", columnList = "user_id"),
           @Index(name = "idx_account_id", columnList = "account_id"),
           @Index(name = "idx_document_status", columnList = "status"),
           @Index(name = "idx_document_type", columnList = "documentType")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class KYCDocument {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long documentId;
    
    // User who uploaded the document
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;
    
    // Account for which KYC is being done (matches your AccountService logic)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    @ToString.Exclude
    private Account account;
    
    // Document details
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;
    
    @Column(name = "document_number", length = 50)
    private String documentNumber; // ID number, passport number, etc.
    
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName; // Original file name
    
    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath; // Path where file is stored (matches your FileUploadService)
    
    @Column(name = "file_size")
    private Long fileSize; // File size in bytes
    
    @Column(name = "content_type", length = 100)
    private String contentType; // MIME type (image/jpeg, application/pdf, etc.)
    
    // Status and verification
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.PENDING;
    
    @Column(name = "verification_notes", columnDefinition = "TEXT")
    private String verificationNotes; // Staff comments during verification
    
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason; // Reason if rejected
    
    // Verification staff (matches your approveAccountKYC method signature)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    @ToString.Exclude
    private User verifiedBy; // Staff who verified the document
    
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
    
    // Document expiry (for documents with expiry dates)
    @Column(name = "document_expiry_date")
    private LocalDateTime documentExpiryDate;
    
    // Audit fields
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "uploaded_by")
    private String uploadedBy; // IP address or user agent
    
    // Helper methods for business logic
    public boolean isVerified() {
        return status == DocumentStatus.VERIFIED;
    }

    public boolean isRejected() {
        return status == DocumentStatus.REJECTED;
    }

    public boolean isPending() {
        return status == DocumentStatus.PENDING;
    }

    public boolean isExpired() {
        return documentExpiryDate != null && documentExpiryDate.isBefore(LocalDateTime.now());
    }

    public boolean isExpiringSoon(int daysThreshold) {
        return documentExpiryDate != null && 
               documentExpiryDate.isBefore(LocalDateTime.now().plusDays(daysThreshold));
    }

    public boolean canBeResubmitted() {
        return status == DocumentStatus.REJECTED || isExpired();
    }

    public void markAsVerified(User verifier, String notes) {
        this.status = DocumentStatus.VERIFIED;
        this.verifiedBy = verifier;
        this.verifiedAt = LocalDateTime.now();
        this.verificationNotes = notes;
        this.rejectionReason = null;
    }

    public void markAsRejected(User verifier, String reason) {
        this.status = DocumentStatus.REJECTED;
        this.verifiedBy = verifier;
        this.verifiedAt = LocalDateTime.now();
        this.rejectionReason = reason;
    }

    public void resetToPending() {
        this.status = DocumentStatus.PENDING;
        this.verifiedBy = null;
        this.verifiedAt = null;
        this.verificationNotes = null;
        this.rejectionReason = null;
    }

    public String getFileExtension() {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    public boolean isImageFile() {
        return contentType != null && contentType.startsWith("image/");
    }

    public boolean isPdfFile() {
        return contentType != null && contentType.equals("application/pdf");
    }

    public String getFormattedFileSize() {
        if (fileSize == null) return "Unknown";
        
        long bytes = fileSize;
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    public boolean belongsToUser(Long userId) {
        return user != null && user.getUserId().equals(userId);
    }

    public boolean belongsToAccount(Long accountId) {
        return account != null && account.getAccountId().equals(accountId);
    }

    public long getDaysSinceUpload() {
        return createdAt != null ? 
               java.time.temporal.ChronoUnit.DAYS.between(createdAt.toLocalDate(), LocalDateTime.now().toLocalDate()) : 0;
    }

    public long getDaysUntilExpiry() {
        return documentExpiryDate != null ? 
               java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now().toLocalDate(), documentExpiryDate.toLocalDate()) : -1;
    }
}
