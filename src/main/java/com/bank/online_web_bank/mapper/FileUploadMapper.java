package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.FileUploadRequest;
import com.bank.online_web_bank.dto.response.FileUploadResponse;
import com.bank.online_web_bank.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

/**
 * FileUploadMapper - Simple and comprehensive mapper for file upload operations
 * University Level Implementation for Sri Lankan banking system
 */
public class FileUploadMapper {
    
    // Map upload result to FileUploadResponse
    public static FileUploadResponse toUploadResponse(Map<String, Object> uploadResult) {
        if (uploadResult == null) {
            return null;
        }
        
        return FileUploadResponse.builder()
                .fileId((String) uploadResult.get("fileId"))
                .originalName((String) uploadResult.get("originalName"))
                .category((String) uploadResult.get("category"))
                .fileSize((Long) uploadResult.get("size"))
                .mimeType((String) uploadResult.get("mimeType"))
                .checksum((String) uploadResult.get("checksum"))
                .uploadedBy((String) uploadResult.get("uploadedBy"))
                .uploadedAt((LocalDateTime) uploadResult.get("uploadedAt"))
                .success((Boolean) uploadResult.getOrDefault("success", false))
                .errorMessage((String) uploadResult.get("error"))
                .metadata(safeMapCast(uploadResult.get("metadata")))
                .build();
    }
    
    // Map file info to FileUploadResponse
    public static FileUploadResponse toFileInfoResponse(Map<String, Object> fileInfo) {
        if (fileInfo == null) {
            return null;
        }
        
        return FileUploadResponse.builder()
                .fileId((String) fileInfo.get("fileId"))
                .originalName((String) fileInfo.get("originalName"))
                .category((String) fileInfo.get("category"))
                .fileSize((Long) fileInfo.get("fileSize"))
                .mimeType((String) fileInfo.get("mimeType"))
                .checksum((String) fileInfo.get("checksum"))
                .uploadedBy((String) fileInfo.get("uploadedBy"))
                .uploadedAt((LocalDateTime) fileInfo.get("uploadedAt"))
                .deleted((Boolean) fileInfo.getOrDefault("deleted", false))
                .metadata(safeMapCast(fileInfo.get("metadata")))
                .success((Boolean) fileInfo.getOrDefault("success", true))
                .build();
    }
    
    // Convert FileUploadRequest to metadata map
    public static Map<String, String> toMetadataMap(FileUploadRequest request) {
        if (request == null) {
            return new HashMap<>();
        }
        
        Map<String, String> metadata = new HashMap<>();
        
        if (request.getDescription() != null) {
            metadata.put("description", request.getDescription());
        }
        
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            metadata.put("tags", String.join(",", request.getTags()));
        }
        
        if (request.getDocumentType() != null) {
            metadata.put("documentType", request.getDocumentType());
        }
        
        if (request.getConfidential() != null) {
            metadata.put("confidential", request.getConfidential().toString());
        }
        
        if (request.getExpiryDate() != null) {
            metadata.put("expiryDate", request.getExpiryDate().toString());
        }
        
        if (request.getCustomMetadata() != null) {
            metadata.putAll(request.getCustomMetadata());
        }
        
        return metadata;
    }
    
    // Convert multiple upload results to responses
    public static List<FileUploadResponse> toUploadResponseList(List<Map<String, Object>> uploadResults) {
        if (uploadResults == null) {
            return null;
        }
        
        return uploadResults.stream()
                .map(FileUploadMapper::toUploadResponse)
                .collect(Collectors.toList());
    }
    
    // Create upload request from MultipartFile and parameters
    public static FileUploadRequest toUploadRequest(MultipartFile file, String category, 
                                                   String description, List<String> tags) {
        return FileUploadRequest.builder()
                .file(file)
                .category(category)
                .description(description)
                .tags(tags)
                .build();
    }
    
    // Create bulk upload summary
    public static Map<String, Object> toBulkUploadSummary(List<Map<String, Object>> results) {
        if (results == null || results.isEmpty()) {
            return new HashMap<>();
        }
        
        long successCount = results.stream()
                .mapToLong(r -> (Boolean) r.getOrDefault("success", false) ? 1 : 0)
                .sum();
        
        long failureCount = results.size() - successCount;
        
        long totalSize = results.stream()
                .filter(r -> (Boolean) r.getOrDefault("success", false))
                .mapToLong(r -> (Long) r.getOrDefault("size", 0L))
                .sum();
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalFiles", results.size());
        summary.put("successCount", successCount);
        summary.put("failureCount", failureCount);
        summary.put("totalSize", totalSize);
        summary.put("results", toUploadResponseList(results));
        
        return summary;
    }
    
    // Create file validation response
    public static Map<String, Object> toValidationResponse(boolean isValid, String message, 
                                                          List<String> errors) {
        Map<String, Object> response = new HashMap<>();
        response.put("valid", isValid);
        response.put("message", message);
        response.put("errors", errors);
        return response;
    }
    
    // Map file statistics
    public static Map<String, Object> toFileStatistics(long totalFiles, long totalSize, 
                                                       Map<String, Long> categoryCounts,
                                                       Map<String, Long> typeCounts) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalFiles", totalFiles);
        stats.put("totalSize", totalSize);
        stats.put("totalSizeFormatted", formatFileSize(totalSize));
        stats.put("categoryCounts", categoryCounts);
        stats.put("typeCounts", typeCounts);
        return stats;
    }
    
    // Create error response
    public static FileUploadResponse toErrorResponse(String fileName, String errorMessage) {
        return FileUploadResponse.builder()
                .originalName(fileName)
                .success(false)
                .errorMessage(errorMessage)
                .build();
    }
    
    // Helper method to format file size
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }
    
    // Helper method to extract file extension
    public static String getFileExtension(String fileName) {
        if (fileName == null) return "";
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }
    
    // Helper method to determine file category from content
    public static String determineCategory(MultipartFile file, String userCategory) {
        if (userCategory != null && !userCategory.trim().isEmpty()) {
            return userCategory.toUpperCase();
        }
        
        String mimeType = file.getContentType();
        if (mimeType == null) return "GENERAL";
        
        if (mimeType.startsWith("image/")) return "PROFILE";
        if (mimeType.equals("application/pdf")) return "KYC";
        if (mimeType.startsWith("application/msword") || 
            mimeType.startsWith("application/vnd.openxmlformats")) return "ACCOUNT";
        
        return "GENERAL";
    }
    
    // Helper method to validate file for banking context
    public static boolean isValidBankingDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) return false;
        
        String extension = getFileExtension(file.getOriginalFilename());
        List<String> allowedExtensions = List.of("pdf", "jpg", "jpeg", "png", "doc", "docx");
        
        if (!allowedExtensions.contains(extension)) return false;
        
        // Size check - 10MB max
        if (file.getSize() > 10 * 1024 * 1024) return false;
        
        // Basic security check
        String fileName = file.getOriginalFilename();
        if (fileName != null && (fileName.contains("../") || fileName.contains("..\\"))) {
            return false;
        }
        
        return true;
    }
    
    // Helper method to create file permissions map
    public static Map<String, Object> toPermissionsMap(boolean canRead, boolean canWrite, 
                                                      boolean canDelete, User owner) {
        Map<String, Object> permissions = new HashMap<>();
        permissions.put("canRead", canRead);
        permissions.put("canWrite", canWrite);
        permissions.put("canDelete", canDelete);
        permissions.put("owner", owner != null ? owner.getEmail() : null);
        return permissions;
    }
    
    // Helper method to create download response headers
    public static Map<String, String> toDownloadHeaders(String fileName, String mimeType, long fileSize) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", mimeType != null ? mimeType : "application/octet-stream");
        headers.put("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        headers.put("Content-Length", String.valueOf(fileSize));
        headers.put("Cache-Control", "no-cache, no-store, must-revalidate");
        headers.put("Pragma", "no-cache");
        headers.put("Expires", "0");
        return headers;
    }
    
    // Helper method to create sharing response
    public static Map<String, Object> toSharingResponse(String fileId, String shareLink, 
                                                       List<String> sharedWith, String permission) {
        Map<String, Object> response = new HashMap<>();
        response.put("fileId", fileId);
        response.put("shareLink", shareLink);
        response.put("sharedWith", sharedWith);
        response.put("permission", permission);
        response.put("createdAt", LocalDateTime.now());
        return response;
    }
    
    // Helper method to validate file metadata
    public static boolean isValidMetadata(Map<String, String> metadata) {
        if (metadata == null) return true;
        
        // Check for reasonable metadata size
        if (metadata.size() > 20) return false;
        
        // Check key and value lengths
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            if (entry.getKey() == null || entry.getKey().length() > 100) return false;
            if (entry.getValue() != null && entry.getValue().length() > 500) return false;
        }
        
        return true;
    }
    
    // Helper method to sanitize metadata
    public static Map<String, String> sanitizeMetadata(Map<String, String> metadata) {
        if (metadata == null) return new HashMap<>();
        
        Map<String, String> sanitized = new HashMap<>();
        metadata.entrySet().stream()
                .filter(entry -> entry.getKey() != null && !entry.getKey().trim().isEmpty())
                .forEach(entry -> {
                    String key = entry.getKey().trim();
                    String value = entry.getValue() != null ? entry.getValue().trim() : "";
                    if (key.length() <= 100 && value.length() <= 500) {
                        sanitized.put(key, value);
                    }
                });
        
        return sanitized;
    }
    
    // Helper method for safe map casting
    @SuppressWarnings("unchecked")
    private static Map<String, String> safeMapCast(Object obj) {
        if (obj instanceof Map) {
            return (Map<String, String>) obj;
        }
        return new HashMap<>();
    }
}
