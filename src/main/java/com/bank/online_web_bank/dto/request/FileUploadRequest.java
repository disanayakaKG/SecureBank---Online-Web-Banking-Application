package com.bank.online_web_bank.dto.request;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * FileUploadRequest - DTO for file upload operations
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadRequest {
    
    @NotNull(message = "File is required")
    private MultipartFile file;
    
    @Size(max = 50, message = "Category cannot exceed 50 characters")
    private String category;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    private List<String> tags;
    
    @Size(max = 100, message = "Document type cannot exceed 100 characters")
    private String documentType;
    
    private Boolean confidential;
    
    private LocalDate expiryDate;
    
    @Size(max = 200, message = "Folder path cannot exceed 200 characters")
    private String folderPath;
    
    private Map<String, String> customMetadata;
    
    // Validation helper methods
    public boolean hasFile() {
        return file != null && !file.isEmpty();
    }
    
    public boolean hasCategory() {
        return category != null && !category.trim().isEmpty();
    }
    
    public boolean hasDescription() {
        return description != null && !description.trim().isEmpty();
    }
    
    public boolean hasTags() {
        return tags != null && !tags.isEmpty();
    }
    
    public boolean isValidForBanking() {
        if (!hasFile()) return false;
        
        String fileName = file.getOriginalFilename();
        if (fileName == null) return false;
        
        // Check allowed extensions for banking
        String extension = getFileExtension(fileName).toLowerCase();
        List<String> allowedExtensions = List.of("pdf", "jpg", "jpeg", "png", "doc", "docx");
        
        return allowedExtensions.contains(extension);
    }
    
    public boolean isImageFile() {
        if (!hasFile()) return false;
        
        String mimeType = file.getContentType();
        return mimeType != null && mimeType.startsWith("image/");
    }
    
    public boolean isPdfFile() {
        if (!hasFile()) return false;
        
        String mimeType = file.getContentType();
        return "application/pdf".equals(mimeType);
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null) return "";
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1) : "";
    }
    
    public String getFormattedFileSize() {
        if (!hasFile()) return "0 B";
        
        long bytes = file.getSize();
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }
    
    public String getCleanFileName() {
        if (!hasFile()) return "unknown";
        
        String fileName = file.getOriginalFilename();
        if (fileName == null) return "unknown";
        
        // Remove special characters and spaces
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
