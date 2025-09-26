package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.DocumentType;

import java.time.LocalDateTime;

/**
 * KYCDocumentResponse - Comprehensive DTO for KYC document responses
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KYCDocumentResponse {
    
    // Document identification
    private Long documentId;
    private String documentNumber;
    private DocumentType documentType;
    private DocumentStatus status;
    
    // File information
    private String fileName;
    private Long fileSize;
    private String mimeType;
    private String description;
    
    // Upload information
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadedAt;
    
    // Verification information
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifiedAt;
    
    private String verifiedBy;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime rejectedAt;
    
    private String rejectedBy;
    private String rejectionReason;
    private String verificationComments;
    
    // Document expiry
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expiryDate;
    
    // User information
    private Long userId;
    private String userEmail;
    private String userName;
    
    // Additional fields for verification workflow
    private String verificationAction;
    private Boolean canDownload;
    private Boolean canReplace;
    private Boolean canDelete;
    
    // Helper methods for display
    public String getFormattedFileSize() {
        if (fileSize == null || fileSize == 0) return "0 B";
        
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024 * 1024));
    }
    
    public String getDocumentTypeDisplayName() {
        return documentType != null ? documentType.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    public boolean isPending() {
        return DocumentStatus.PENDING.equals(status);
    }
    
    public boolean isVerified() {
        return DocumentStatus.VERIFIED.equals(status);
    }
    
    public boolean isRejected() {
        return DocumentStatus.REJECTED.equals(status);
    }
    
    public boolean needsResubmission() {
        return DocumentStatus.RESUBMISSION_REQUIRED.equals(status);
    }
    
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDateTime.now());
    }
    
    public boolean isImage() {
        return mimeType != null && mimeType.startsWith("image/");
    }
    
    public boolean isPdf() {
        return "application/pdf".equals(mimeType);
    }
    
    public String getFileExtension() {
        if (fileName == null) return "";
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }
    
    public String getFormattedUploadTime() {
        if (uploadedAt == null) return "Unknown";
        
        long hours = java.time.Duration.between(uploadedAt, LocalDateTime.now()).toHours();
        if (hours < 1) return "Just now";
        if (hours < 24) return hours + " hours ago";
        if (hours < 168) return (hours / 24) + " days ago";
        return uploadedAt.toLocalDate().toString();
    }
    
    public String getStatusColor() {
        if (status == null) return "gray";
        switch (status) {
            case PENDING: return "orange";
            case VERIFIED: return "green";
            case REJECTED: return "red";
            case RESUBMISSION_REQUIRED: return "yellow";
            case FLAGGED: return "purple";
            case DELETED: return "gray";
            default: return "gray";
        }
    }
    
    public int getProcessingPriority() {
        if (status == null) return 0;
        switch (status) {
            case PENDING: return 3;
            case RESUBMISSION_REQUIRED: return 2;
            case FLAGGED: return 4;
            case VERIFIED: return 1;
            case REJECTED: return 1;
            default: return 0;
        }
    }
    
    public boolean canBeProcessed() {
        return isPending() || needsResubmission() || status == DocumentStatus.FLAGGED;
    }
    
    public long getDaysUntilExpiry() {
        if (expiryDate == null) return -1;
        return java.time.Duration.between(LocalDateTime.now(), expiryDate).toDays();
    }
    
    public boolean isExpiringSoon() {
        return getDaysUntilExpiry() >= 0 && getDaysUntilExpiry() <= 30;
    }
}
