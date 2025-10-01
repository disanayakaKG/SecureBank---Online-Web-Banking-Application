package com.bank.online_web_bank.service;

import com.bank.online_web_bank.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface FileUploadService {
    
    // ========== FILE UPLOAD OPERATIONS ==========
    
    Map<String, Object> uploadFile(MultipartFile file, String category, User uploadedBy);
    
    List<Map<String, Object>> uploadMultipleFiles(List<MultipartFile> files, String category, User uploadedBy);
    
    Map<String, Object> uploadFileWithMetadata(MultipartFile file, String category, 
                                              Map<String, String> metadata, User uploadedBy);
    
    Map<String, Object> uploadFileToFolder(MultipartFile file, String category, String folderPath, User uploadedBy);
    
    Map<String, Object> replaceFile(String fileId, MultipartFile newFile, User replacedBy);
    
    // ========== FILE DOWNLOAD OPERATIONS ==========
    
    byte[] downloadFile(String fileId, User requestedBy);

    InputStream downloadFileAsStream(String fileId, User requestedBy);

    String generateTemporaryDownloadURL(String fileId, int validityMinutes, User requestedBy);

    byte[] downloadFilesAsZip(List<String> fileIds, User requestedBy);
    
    // ========== FILE MANAGEMENT ==========
    
    Map<String, Object> getFileInfo(String fileId);
    
    Map<String, Object> updateFileMetadata(String fileId, Map<String, String> metadata, User updatedBy);

    Map<String, Object> moveFile(String fileId, String newFolderPath, User movedBy);

    Map<String, Object> copyFile(String fileId, String destinationPath, User copiedBy);

    Map<String, Object> renameFile(String fileId, String newFileName, User renamedBy);

    void deleteFile(String fileId, User deletedBy);

    Map<String, Object> restoreFile(String fileId, User restoredBy);
    
    // ========== FILE VALIDATION ==========
    
    boolean validateFileFormat(MultipartFile file, List<String> allowedFormats);

    boolean validateFileSize(MultipartFile file, long maxSizeBytes);

    boolean validateFileContent(MultipartFile file, String expectedType);

    boolean scanFileForViruses(MultipartFile file);

    boolean validateImageDimensions(MultipartFile file, int maxWidth, int maxHeight);

    boolean validateFileName(String fileName);
    
    // ========== FILE SECURITY ==========

    Map<String, Object> encryptFile(String fileId, User encryptedBy);

    byte[] decryptFile(String fileId, User decryptedBy);

    String generateFileHash(MultipartFile file);

    boolean verifyFileIntegrity(String fileId, String expectedHash);

    Map<String, Object> applyWatermark(String fileId, String watermarkText, User appliedBy);
    
    // ========== FILE ORGANIZATION ==========

    Map<String, Object> createFolder(String folderName, String parentPath, User createdBy);

    List<Map<String, Object>> listFolderContents(String folderPath);

    List<Map<String, Object>> searchFiles(String searchTerm, String category, User searchedBy);

    List<Map<String, Object>> filterFiles(String category, String fileType, 
                                         java.time.LocalDateTime uploadDateFrom,
                                         java.time.LocalDateTime uploadDateTo,
                                         User filteredBy);
    
    List<Map<String, Object>> getUserFiles(User user, String category);

    List<Map<String, Object>> getRecentFiles(User user, int limit);
    
    // ========== FILE PROCESSING ==========

    byte[] generateImageThumbnail(String fileId, int width, int height);

    Map<String, Object> convertImageFormat(String fileId, String targetFormat, User convertedBy);

    String extractTextFromDocument(String fileId);

    byte[] generatePDFPreview(String fileId, int pageNumber);

    Map<String, Object> compressFile(String fileId, User compressedBy);

    Map<String, Object> convertToPDF(String fileId, User convertedBy);
    
    // ========== FILE SHARING ==========

    void shareFileWithUsers(String fileId, List<User> users, String permission, User sharedBy);

    String generatePublicShareLink(String fileId, int validityDays, String permission, User sharedBy);

    void revokeFileAccess(String fileId, User user, User revokedBy);

    Map<String, Object> getFileSharingInfo(String fileId);
    
    // ========== FILE VERSIONING ==========

    Map<String, Object> createFileVersion(String fileId, MultipartFile newVersion, User createdBy);

    List<Map<String, Object>> getFileVersions(String fileId);

    Map<String, Object> restoreFileVersion(String fileId, String versionId, User restoredBy);

    void deleteFileVersion(String fileId, String versionId, User deletedBy);
    
    // ========== FILE BACKUP & RECOVERY ==========

    void backupFile(String fileId, String backupLocation);

    Map<String, Object> restoreFileFromBackup(String fileId, String backupId, User restoredBy);

    void scheduleAutomaticBackup(String category, String frequency, String backupLocation);

    Map<String, Object> getBackupStatus(String fileId);
    
    // ========== FILE ANALYTICS ==========

    Map<String, Object> getFileUsageStatistics();

    Map<String, Object> getStorageUsageByCategory();

    Map<String, Object> getUserStorageUsage(User user);

    List<Map<String, Object>> getFileAccessLogs(String fileId, int limit);

    List<Map<String, Object>> getMostAccessedFiles(int limit);
    
    // ========== FILE CLEANUP ==========

    void cleanupTemporaryFiles();

    void deleteOrphanedFiles();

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