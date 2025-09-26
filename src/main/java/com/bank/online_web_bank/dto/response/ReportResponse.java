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
 * ReportResponse - Comprehensive DTO for report responses
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportResponse {
    
    // Report identification
    private String reportType;
    private String title;
    private String description;
    
    // Report data
    private Map<String, Object> data;
    
    // Generation information
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedAt;
    
    private String generatedBy;
    private String format;
    private Long size;
    
    // Status information
    private Boolean success;
    private String errorMessage;
    
    // Export information
    private String downloadUrl;
    private String shareUrl;
    
    // Helper methods for display
    public String getFormattedSize() {
        if (size == null || size == 0) return "0 B";
        
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        return String.format("%.1f MB", size / (1024.0 * 1024));
    }
    
    public String getReportTypeDisplayName() {
        if (reportType == null) return "Unknown";
        return reportType.replace("_", " ");
    }
    
    public boolean isSuccessful() {
        return Boolean.TRUE.equals(success);
    }
    
    public boolean hasError() {
        return errorMessage != null && !errorMessage.trim().isEmpty();
    }
    
    public boolean hasData() {
        return data != null && !data.isEmpty();
    }
    
    public String getFormattedGeneratedTime() {
        if (generatedAt == null) return "Unknown";
        
        long hours = java.time.Duration.between(generatedAt, LocalDateTime.now()).toHours();
        if (hours < 1) return "Just now";
        if (hours < 24) return hours + " hours ago";
        return generatedAt.toLocalDate().toString();
    }
}
