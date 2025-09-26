package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import com.bank.online_web_bank.enums.DocumentType;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * KYCDocumentUploadRequest - DTO for KYC document upload
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KYCDocumentUploadRequest {
    
    @NotNull(message = "Document type is required")
    private DocumentType documentType;
    
    @NotNull(message = "File is required")
    private MultipartFile file;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    private LocalDateTime expiryDate; // For documents with expiry
    
    @Size(max = 100, message = "Document number cannot exceed 100 characters")
    private String documentNumber; // NIC number, passport number, etc.
    
    // Validation helper methods
    public boolean hasFile() {
        return file != null && !file.isEmpty();
    }
    
    public boolean hasDescription() {
        return description != null && !description.trim().isEmpty();
    }
    
    public boolean isValidFileSize() {
        if (!hasFile()) return false;
        
        // Max 10MB for documents, 2MB for photos
        long maxSize = documentType == DocumentType.PROFILE_PHOTO ? 
                      2 * 1024 * 1024 : 10 * 1024 * 1024;
        
        return file.getSize() <= maxSize;
    }
    
    public boolean isValidFileType() {
        if (!hasFile()) return false;
        
        String mimeType = file.getContentType();
        if (mimeType == null) return false;
        
        switch (documentType) {
            case PROFILE_PHOTO:
                return mimeType.startsWith("image/");
            case NIC:
            case PASSPORT:
            case PROOF_OF_ADDRESS:
            case BANK_STATEMENT:
            case SALARY_CERTIFICATE:
                return mimeType.equals("application/pdf") || mimeType.startsWith("image/");
            default:
                return true;
        }
    }
    
    public String getFileExtension() {
        if (!hasFile()) return "";
        
        String fileName = file.getOriginalFilename();
        if (fileName == null) return "";
        
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }
    
    public String getFormattedFileSize() {
        if (!hasFile()) return "0 B";
        
        long bytes = file.getSize();
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024));
    }
    
    public boolean isValidForKYC() {
        return hasFile() && isValidFileSize() && isValidFileType();
    }
}
