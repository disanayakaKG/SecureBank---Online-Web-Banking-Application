package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuditLogResponse {
    
    private Long auditLogId;
    private Long userId;
    private String userName;
    private String action;
    private String details;
    private String ipAddress;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
    
    private String userAgent;
    private String sessionId;
    private String status;
    
    // Helper methods
    public String getFormattedTimestamp() {
        return timestamp != null ? timestamp.toString() : "N/A";
    }
    
    public boolean isSecurityRelated() {
        return action != null && (action.contains("LOGIN") || action.contains("PASSWORD") || action.contains("SECURITY"));
    }
}
