package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.DocumentType;

import java.time.LocalDateTime;

/**
 * KYCDocument Entity - University Level Banking System
 * Represents KYC documents uploaded by customers for verification
 */
@Entity
@Table(name = "kyc_documents", 
       indexes = {
           @Index(name = "idx_document_number", columnList = "documentNumber"),
           @Index(name = "idx_user_id", columnList = "user_id"),
           @Index(name = "idx_document_type", columnList = "documentType"),
           @Index(name = "idx_status", columnList = "status"),
           @Index(name = "idx_uploaded_at", columnList = "uploadedAt")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KYCDocument {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long documentId;
    
    @Column(name = "document_number", unique = true, nullable = false, length = 50)
    private String documentNumber; // KYC document reference number
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user; // Document owner
    
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.PENDING;
    
    // File information
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;
    
    @Column(name = "file_id", nullable = false, length = 100)
    private String fileId; // Reference to file in storage system
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Column(name = "mime_type", length = 100)
    private String mimeType;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    // Upload tracking
    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Verification tracking
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    @ToString.Exclude
    private User verifiedBy;
    
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
    
    @Column(name = "verification_comments", columnDefinition = "TEXT")
    private String verificationComments;
    
    // Rejection tracking
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rejected_by")
    @ToString.Exclude
    private User rejectedBy;
    
    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;
    
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;
    
    // Document validity
    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;
    
    // Business methods
    public boolean isPending() {
        return status == DocumentStatus.PENDING;
    }
    
    public boolean isVerified() {
        return status == DocumentStatus.VERIFIED;
    }
    
    public boolean isRejected() {
        return status == DocumentStatus.REJECTED;
    }
    
    public boolean needsResubmission() {
        return status == DocumentStatus.RESUBMISSION_REQUIRED;
    }
    
    public boolean isExpired() {
        return expiryDate != null && LocalDateTime.now().isAfter(expiryDate);
    }
    
    public boolean canBeVerified() {
        return isPending() || needsResubmission() || status == DocumentStatus.FLAGGED;
    }
    
    public boolean canBeRejected() {
        return isPending() || status == DocumentStatus.FLAGGED;
    }
    
    public boolean isImage() {
        return mimeType != null && mimeType.startsWith("image/");
    }
    
    public boolean isPdf() {
        return "application/pdf".equals(mimeType);
    }
    
    public void verify(User verifier, String comments) {
        this.status = DocumentStatus.VERIFIED;
        this.verifiedBy = verifier;
        this.verifiedAt = LocalDateTime.now();
        this.verificationComments = comments;
    }
    
    public void reject(User rejector, String reason) {
        this.status = DocumentStatus.REJECTED;
        this.rejectedBy = rejector;
        this.rejectedAt = LocalDateTime.now();
        this.rejectionReason = reason;
    }
    
    public String getFileExtension() {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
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

    public long getDaysSinceUpload() {
        return uploadedAt != null ? 
               java.time.temporal.ChronoUnit.DAYS.between(uploadedAt.toLocalDate(), LocalDateTime.now().toLocalDate()) : 0;
    }

    public long getDaysUntilExpiry() {
        return expiryDate != null ? 
               java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now().toLocalDate(), expiryDate.toLocalDate()) : -1;
    }
}
