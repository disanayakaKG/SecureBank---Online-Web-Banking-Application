package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * FileUploadResponse - Comprehensive DTO for file upload results
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FileUploadResponse {
    
    // File identification
    private String fileId;
    private String originalName;
    private String category;
    
    // File properties
    private Long fileSize;
    private String mimeType;
    private String checksum;
    
    // Upload information
    private String uploadedBy;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadedAt;
    
    // Status information
    private Boolean success;
    private String errorMessage;
    private Boolean deleted;
    
    // Additional data
    private Map<String, String> metadata;
    private String downloadUrl;
    private String shareLink;
    
    // Helper methods for display
    public String getFormattedFileSize() {
        if (fileSize == null) return "Unknown";
        
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024 * 1024));
    }
    
    public String getFileExtension() {
        if (originalName == null) return "";
        int lastDot = originalName.lastIndexOf('.');
        return lastDot > 0 ? originalName.substring(lastDot + 1).toLowerCase() : "";
    }
    
    public boolean isSuccessful() {
        return Boolean.TRUE.equals(success);
    }
    
    public boolean hasError() {
        return errorMessage != null && !errorMessage.trim().isEmpty();
    }
    
    public boolean isImage() {
        return mimeType != null && mimeType.startsWith("image/");
    }
    
    public boolean isPdf() {
        return "application/pdf".equals(mimeType);
    }
    
    public boolean isDocument() {
        if (mimeType == null) return false;
        return mimeType.startsWith("application/msword") ||
               mimeType.startsWith("application/vnd.openxmlformats") ||
               mimeType.equals("application/pdf");
    }
    
    public String getDisplayName() {
        return originalName != null ? originalName : fileId;
    }
    
    public String getFormattedUploadTime() {
        if (uploadedAt == null) return "Unknown";
        
        long hours = java.time.Duration.between(uploadedAt, LocalDateTime.now()).toHours();
        if (hours < 1) return "Just now";
        if (hours < 24) return hours + " hours ago";
        if (hours < 168) return (hours / 24) + " days ago";
        return uploadedAt.toLocalDate().toString();
    }
    
    public String getFileTypeIcon() {
        String extension = getFileExtension();
        switch (extension) {
            case "pdf": return "file-pdf";
            case "doc": case "docx": return "file-word";
            case "jpg": case "jpeg": case "png": case "gif": return "file-image";
            case "xlsx": case "xls": return "file-excel";
            default: return "file";
        }
    }
    
    public boolean canPreview() {
        return isImage() || isPdf();
    }
    
    public String getStatusColor() {
        if (Boolean.TRUE.equals(deleted)) return "red";
        if (Boolean.TRUE.equals(success)) return "green";
        if (hasError()) return "red";
        return "gray";
    }
}
