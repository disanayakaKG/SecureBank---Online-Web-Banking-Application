package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.request.KYCDocumentUploadRequest;
import com.bank.online_web_bank.dto.response.KYCDocumentResponse;
import com.bank.online_web_bank.entity.KYCDocument;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.DocumentType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * KYCDocumentMapper - Simple mapper for KYC document operations
 * University Level Implementation for Sri Lankan banking system
 */
public class KYCDocumentMapper {
    
    // KYCDocument entity → KYCDocumentResponse
    public static KYCDocumentResponse toResponse(KYCDocument document) {
        if (document == null) {
            return null;
        }
        
        return KYCDocumentResponse.builder()
                .documentId(document.getDocumentId())
                .documentNumber(document.getDocumentNumber())
                .documentType(document.getDocumentType())
                .status(document.getStatus())
                .fileName(document.getFileName())
                .fileSize(document.getFileSize())
                .mimeType(document.getMimeType())
                .description(document.getDescription())
                .uploadedAt(document.getUploadedAt())
                .verifiedAt(document.getVerifiedAt())
                .verifiedBy(document.getVerifiedBy() != null ? document.getVerifiedBy().getFullName() : null)
                .rejectedAt(document.getRejectedAt())
                .rejectedBy(document.getRejectedBy() != null ? document.getRejectedBy().getFullName() : null)
                .rejectionReason(document.getRejectionReason())
                .verificationComments(document.getVerificationComments())
                .expiryDate(document.getExpiryDate())
                .userId(document.getUser().getUserId())
                .userEmail(document.getUser().getEmail())
                .userName(document.getUser().getFullName())
                .build();
    }
    
    // KYCDocumentUploadRequest → KYCDocument entity
    public static KYCDocument toEntity(KYCDocumentUploadRequest request, User user, String fileId) {
        if (request == null || user == null) {
            return null;
        }
        
        return KYCDocument.builder()
                .user(user)
                .documentType(request.getDocumentType())
                .documentNumber(generateDocumentNumber(request.getDocumentType()))
                .fileName(request.getFile().getOriginalFilename())
                .fileId(fileId)
                .fileSize(request.getFile().getSize())
                .mimeType(request.getFile().getContentType())
                .description(request.getDescription())
                .status(DocumentStatus.PENDING)
                .uploadedAt(LocalDateTime.now())
                .expiryDate(request.getExpiryDate())
                .build();
    }
    
    // Convert multiple documents to responses
    public static List<KYCDocumentResponse> toResponseList(List<KYCDocument> documents) {
        if (documents == null) {
            return null;
        }
        
        return documents.stream()
                .map(KYCDocumentMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // Create summary response for dashboard
    public static KYCDocumentResponse toSummaryResponse(KYCDocument document) {
        if (document == null) {
            return null;
        }
        
        return KYCDocumentResponse.builder()
                .documentId(document.getDocumentId())
                .documentNumber(document.getDocumentNumber())
                .documentType(document.getDocumentType())
                .status(document.getStatus())
                .fileName(document.getFileName())
                .uploadedAt(document.getUploadedAt())
                .verifiedAt(document.getVerifiedAt())
                .build();
    }
    
    // Helper method to generate document number
    private static String generateDocumentNumber(DocumentType documentType) {
        return "KYC" + documentType.name().substring(0, 3) + System.currentTimeMillis();
    }
    
    // Helper method to format file size
    public static String formatFileSize(Long bytes) {
        if (bytes == null || bytes == 0) return "0 B";
        
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }
    
    // Helper method to check if document is expired
    public static boolean isDocumentExpired(KYCDocument document) {
        if (document.getExpiryDate() == null) return false;
        return document.getExpiryDate().isBefore(LocalDateTime.now());
    }
    
    // Helper method to create verification result
    public static KYCDocumentResponse toVerificationResponse(KYCDocument document, String action, String comments) {
        KYCDocumentResponse response = toResponse(document);
        if (response != null) {
            response.setVerificationAction(action);
            response.setVerificationComments(comments);
        }
        return response;
    }
}
