package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * FileUploadService - University Level Interface
 * Comprehensive file management system for banking operations
 * Handles document uploads, storage, validation, security, and lifecycle management
 */
public interface FileUploadService {
    
    // ========== FILE UPLOAD OPERATIONS ==========
    
    /**
     * Upload single file
     */
    Map<String, Object> uploadFile(MultipartFile file, String category, User uploadedBy);
    
    /**
     * Upload multiple files
     */
    List<Map<String, Object>> uploadMultipleFiles(List<MultipartFile> files, String category, User uploadedBy);
    
    /**
     * Upload file with metadata
     */
    Map<String, Object> uploadFileWithMetadata(MultipartFile file, String category, 
                                              Map<String, String> metadata, User uploadedBy);
    
    /**
     * Upload file to specific folder
     */
    Map<String, Object> uploadFileToFolder(MultipartFile file, String category, String folderPath, User uploadedBy);
    
    /**
     * Replace existing file
     */
    Map<String, Object> replaceFile(String fileId, MultipartFile newFile, User replacedBy);
    
    // ========== FILE DOWNLOAD OPERATIONS ==========
    
    /**
     * Download file by ID
     */
    byte[] downloadFile(String fileId, User requestedBy);
    
    /**
     * Download file as stream
     */
    InputStream downloadFileAsStream(String fileId, User requestedBy);
    
    /**
     * Generate temporary download URL
     */
    String generateTemporaryDownloadURL(String fileId, int validityMinutes, User requestedBy);
    
    /**
     * Download files as ZIP archive
     */
    byte[] downloadFilesAsZip(List<String> fileIds, User requestedBy);
    
    // ========== FILE MANAGEMENT ==========
    
    /**
     * Get file information
     */
    Map<String, Object> getFileInfo(String fileId);
    
    /**
     * Update file metadata
     */
    Map<String, Object> updateFileMetadata(String fileId, Map<String, String> metadata, User updatedBy);
    
    /**
     * Move file to different folder
     */
    Map<String, Object> moveFile(String fileId, String newFolderPath, User movedBy);
    
    /**
     * Copy file
     */
    Map<String, Object> copyFile(String fileId, String destinationPath, User copiedBy);
    
    /**
     * Rename file
     */
    Map<String, Object> renameFile(String fileId, String newFileName, User renamedBy);
    
    /**
     * Delete file
     */
    void deleteFile(String fileId, User deletedBy);
    
    /**
     * Restore deleted file
     */
    Map<String, Object> restoreFile(String fileId, User restoredBy);
    
    // ========== FILE VALIDATION ==========
    
    /**
     * Validate file format
     */
    boolean validateFileFormat(MultipartFile file, List<String> allowedFormats);
    
    /**
     * Validate file size
     */
    boolean validateFileSize(MultipartFile file, long maxSizeBytes);
    
    /**
     * Validate file content
     */
    boolean validateFileContent(MultipartFile file, String expectedType);
    
    /**
     * Scan file for viruses
     */
    boolean scanFileForViruses(MultipartFile file);
    
    /**
     * Validate image dimensions
     */
    boolean validateImageDimensions(MultipartFile file, int maxWidth, int maxHeight);
    
    /**
     * Check file name validity
     */
    boolean validateFileName(String fileName);
    
    // ========== FILE SECURITY ==========
    
    /**
     * Encrypt file
     */
    Map<String, Object> encryptFile(String fileId, User encryptedBy);
    
    /**
     * Decrypt file
     */
    byte[] decryptFile(String fileId, User decryptedBy);
    
    /**
     * Generate file hash
     */
    String generateFileHash(MultipartFile file);
    
    /**
     * Verify file integrity
     */
    boolean verifyFileIntegrity(String fileId, String expectedHash);
    
    /**
     * Apply watermark to image
     */
    Map<String, Object> applyWatermark(String fileId, String watermarkText, User appliedBy);
    
    // ========== FILE ORGANIZATION ==========
    
    /**
     * Create folder
     */
    Map<String, Object> createFolder(String folderName, String parentPath, User createdBy);
    
    /**
     * List folder contents
     */
    List<Map<String, Object>> listFolderContents(String folderPath);
    
    /**
     * Search files
     */
    List<Map<String, Object>> searchFiles(String searchTerm, String category, User searchedBy);
    
    /**
     * Filter files by criteria
     */
    List<Map<String, Object>> filterFiles(String category, String fileType, 
                                         java.time.LocalDateTime uploadDateFrom,
                                         java.time.LocalDateTime uploadDateTo,
                                         User filteredBy);
    
    /**
     * Get user's files
     */
    List<Map<String, Object>> getUserFiles(User user, String category);
    
    /**
     * Get recent files
     */
    List<Map<String, Object>> getRecentFiles(User user, int limit);
    
    // ========== FILE PROCESSING ==========
    
    /**
     * Generate image thumbnail
     */
    byte[] generateImageThumbnail(String fileId, int width, int height);
    
    /**
     * Convert image format
     */
    Map<String, Object> convertImageFormat(String fileId, String targetFormat, User convertedBy);
    
    /**
     * Extract text from document
     */
    String extractTextFromDocument(String fileId);
    
    /**
     * Generate PDF preview
     */
    byte[] generatePDFPreview(String fileId, int pageNumber);
    
    /**
     * Compress file
     */
    Map<String, Object> compressFile(String fileId, User compressedBy);
    
    /**
     * Convert document to PDF
     */
    Map<String, Object> convertToPDF(String fileId, User convertedBy);
    
    // ========== FILE SHARING ==========
    
    /**
     * Share file with users
     */
    void shareFileWithUsers(String fileId, List<User> users, String permission, User sharedBy);
    
    /**
     * Generate public share link
     */
    String generatePublicShareLink(String fileId, int validityDays, String permission, User sharedBy);
    
    /**
     * Revoke file access
     */
    void revokeFileAccess(String fileId, User user, User revokedBy);
    
    /**
     * Get file sharing info
     */
    Map<String, Object> getFileSharingInfo(String fileId);
    
    // ========== FILE VERSIONING ==========
    
    /**
     * Create file version
     */
    Map<String, Object> createFileVersion(String fileId, MultipartFile newVersion, User createdBy);
    
    /**
     * Get file versions
     */
    List<Map<String, Object>> getFileVersions(String fileId);
    
    /**
     * Restore file version
     */
    Map<String, Object> restoreFileVersion(String fileId, String versionId, User restoredBy);
    
    /**
     * Delete file version
     */
    void deleteFileVersion(String fileId, String versionId, User deletedBy);
    
    // ========== FILE BACKUP & RECOVERY ==========
    
    /**
     * Backup file to external storage
     */
    void backupFile(String fileId, String backupLocation);
    
    /**
     * Restore file from backup
     */
    Map<String, Object> restoreFileFromBackup(String fileId, String backupId, User restoredBy);
    
    /**
     * Schedule automatic backup
     */
    void scheduleAutomaticBackup(String category, String frequency, String backupLocation);
    
    /**
     * Get backup status
     */
    Map<String, Object> getBackupStatus(String fileId);
    
    // ========== FILE ANALYTICS ==========
    
    /**
     * Get file usage statistics
     */
    Map<String, Object> getFileUsageStatistics();
    
    /**
     * Get storage usage by category
     */
    Map<String, Object> getStorageUsageByCategory();
    
    /**
     * Get user storage usage
     */
    Map<String, Object> getUserStorageUsage(User user);
    
    /**
     * Get file access logs
     */
    List<Map<String, Object>> getFileAccessLogs(String fileId, int limit);
    
    /**
     * Get most accessed files
     */
    List<Map<String, Object>> getMostAccessedFiles(int limit);
    
    // ========== FILE CLEANUP ==========
    
    /**
     * Clean up temporary files
     */
    void cleanupTemporaryFiles();
    
    /**
     * Delete orphaned files
     */
    void deleteOrphanedFiles();
    
    /**
     * Archive old files
     */
    void archiveOldFiles(int retentionDays, String category);
    
    /**
     * Compress old files
     */
    void compressOldFiles(int daysOld);
    
    // ========== FILE PERMISSIONS ==========
    
    /**
     * Set file permissions
     */
    void setFilePermissions(String fileId, User user, String permission, User setBy);
    
    /**
     * Get file permissions
     */
    Map<String, Object> getFilePermissions(String fileId);
    
    /**
     * Check user file access
     */
    boolean hasFileAccess(String fileId, User user, String permission);
    
    /**
     * Get user accessible files
     */
    List<Map<String, Object>> getUserAccessibleFiles(User user, String category);
    
    // ========== BULK OPERATIONS ==========
    
    /**
     * Bulk delete files
     */
    void bulkDeleteFiles(List<String> fileIds, User deletedBy);
    
    /**
     * Bulk move files
     */
    void bulkMoveFiles(List<String> fileIds, String destinationPath, User movedBy);
    
    /**
     * Bulk update metadata
     */
    void bulkUpdateMetadata(List<String> fileIds, Map<String, String> metadata, User updatedBy);
    
    /**
     * Bulk download files
     */
    byte[] bulkDownloadFiles(List<String> fileIds, User requestedBy);
    
    // ========== FILE TEMPLATES ==========
    
    /**
     * Create file template
     */
    Map<String, Object> createFileTemplate(String templateName, MultipartFile templateFile, 
                                          String category, User createdBy);
    
    /**
     * Use file template
     */
    Map<String, Object> createFileFromTemplate(String templateId, String fileName, 
                                              Map<String, String> parameters, User createdBy);
    
    /**
     * Get available templates
     */
    List<Map<String, Object>> getAvailableTemplates(String category);
    
    /**
     * Update file template
     */
    Map<String, Object> updateFileTemplate(String templateId, MultipartFile newTemplateFile, User updatedBy);
    
    // ========== FILE INTEGRATION ==========
    
    /**
     * Import file from URL
     */
    Map<String, Object> importFileFromURL(String url, String category, User importedBy);
    
    /**
     * Export file to external system
     */
    void exportFileToExternalSystem(String fileId, String systemEndpoint, 
                                   Map<String, String> headers, User exportedBy);
    
    /**
     * Sync with cloud storage
     */
    void syncWithCloudStorage(String fileId, String cloudProvider);
    
    /**
     * Import from cloud storage
     */
    Map<String, Object> importFromCloudStorage(String cloudPath, String category, User importedBy);
    
    // ========== FILE MONITORING ==========
    
    /**
     * Monitor file changes
     */
    void startFileMonitoring(String fileId, User monitoredBy);
    
    /**
     * Stop file monitoring
     */
    void stopFileMonitoring(String fileId, User stoppedBy);
    
    /**
     * Get file change history
     */
    List<Map<String, Object>> getFileChangeHistory(String fileId);
    
    /**
     * Alert on file changes
     */
    void alertOnFileChanges(String fileId, List<User> alertUsers, User setBy);
    
    // ========== FILE CATEGORIES ==========
    
    /**
     * Create file category
     */
    void createFileCategory(String categoryName, String description, 
                           Map<String, Object> settings, User createdBy);
    
    /**
     * Get category settings
     */
    Map<String, Object> getCategorySettings(String category);
    
    /**
     * Update category settings
     */
    void updateCategorySettings(String category, Map<String, Object> settings, User updatedBy);
    
    /**
     * Get available categories
     */
    List<String> getAvailableCategories();
    
    // ========== FILE WORKFLOW ==========
    
    /**
     * Submit file for approval
     */
    void submitFileForApproval(String fileId, List<User> approvers, User submittedBy);
    
    /**
     * Approve file
     */
    void approveFile(String fileId, String comments, User approvedBy);
    
    /**
     * Reject file
     */
    void rejectFile(String fileId, String reason, User rejectedBy);
    
    /**
     * Get file approval status
     */
    Map<String, Object> getFileApprovalStatus(String fileId);
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Generate unique file ID
     */
    String generateFileId();
    
    /**
     * Get file extension
     */
    String getFileExtension(String fileName);
    
    /**
     * Get MIME type
     */
    String getMimeType(MultipartFile file);
    
    /**
     * Calculate file checksum
     */
    String calculateFileChecksum(MultipartFile file);
    
    /**
     * Check storage quota
     */
    boolean checkStorageQuota(User user, long fileSize);
    
    /**
     * Get remaining storage quota
     */
    long getRemainingStorageQuota(User user);
    
    /**
     * Clean file name
     */
    String cleanFileName(String fileName);
    
    /**
     * Check if file exists
     */
    boolean fileExists(String fileId);
    
    /**
     * Get file path
     */
    String getFilePath(String fileId);
    
    /**
     * Get allowed file types for category
     */
    List<String> getAllowedFileTypes(String category);
    
    /**
     * Get maximum file size for category
     */
    long getMaxFileSizeForCategory(String category);
}