package com.bank.online_web_bank.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.bank.online_web_bank.enums.NotificationType;
import com.bank.online_web_bank.enums.NotificationChannel;
import com.bank.online_web_bank.enums.NotificationStatus;

import java.time.LocalDateTime;

/**
 * NotificationResponse - Comprehensive DTO for notification responses
 * University Level Implementation with Sri Lankan banking context
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationResponse {
    
    // Notification identification
    private Long notificationId;
    private String title;
    private String message;
    
    // Classification
    private NotificationType type;
    private NotificationChannel channel;
    private NotificationStatus status;
    
    // Read status
    private Boolean isRead;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime readAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sentAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveredAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime failedAt;
    
    // Delivery information
    private String failureReason;
    private Integer retryCount;
    private Integer priority;
    
    // User information
    private Long userId;
    private String userEmail;
    
    // Helper methods for display
    public String getTypeDisplayName() {
        return type != null ? type.getDisplayName() : "Unknown";
    }
    
    public String getChannelDisplayName() {
        return channel != null ? channel.getDisplayName() : "Unknown";
    }
    
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "Unknown";
    }
    
    public boolean isUnread() {
        return !Boolean.TRUE.equals(isRead);
    }
    
    public boolean isPending() {
        return status != null && status.isPending();
    }
    
    public boolean isSent() {
        return status != null && status.isSent();
    }
    
    public boolean isDelivered() {
        return status != null && status.isDelivered();
    }
    
    public boolean isFailed() {
        return status != null && status.isFailed();
    }
    
    public boolean isHighPriority() {
        return priority != null && priority >= 7;
    }
    
    public String getPriorityLevel() {
        if (priority == null) return "Normal";
        if (priority >= 9) return "Critical";
        if (priority >= 7) return "High";
        if (priority >= 5) return "Normal";
        if (priority >= 3) return "Low";
        return "Very Low";
    }
    
    public String getFormattedAge() {
        if (createdAt == null) return "Unknown";
        
        long minutes = java.time.Duration.between(createdAt, LocalDateTime.now()).toMinutes();
        
        if (minutes < 60) {
            return minutes + " minutes ago";
        } else if (minutes < 24 * 60) {
            return (minutes / 60) + " hours ago";
        } else {
            return (minutes / (24 * 60)) + " days ago";
        }
    }
    
    public String getStatusColor() {
        if (status == null) return "gray";
        switch (status) {
            case PENDING: return "orange";
            case SENT: return "blue";
            case DELIVERED: return "green";
            case READ: return "green";
            case FAILED: return "red";
            case CANCELLED: return "gray";
            case EXPIRED: return "brown";
            default: return "gray";
        }
    }
    
    public String getTypeIcon() {
        if (type == null) return "bell";
        switch (type) {
            case TRANSACTION: return "credit-card";
            case ACCOUNT: return "user";
            case LOAN: return "home";
            case SECURITY: return "shield";
            case KYC: return "file-text";
            case SUPPORT: return "help-circle";
            case PROMOTIONAL: return "gift";
            case SYSTEM: return "settings";
            case SUMMARY: return "bar-chart";
            case MAINTENANCE: return "tool";
            default: return "bell";
        }
    }
    
    public boolean canRetry() {
        return isFailed() && (retryCount == null || retryCount < 3);
    }
    
    public boolean isExpired() {
        if (createdAt == null) return false;
        // Consider notifications older than 30 days as expired
        return createdAt.isBefore(LocalDateTime.now().minusDays(30));
    }
    
    public boolean isRecentlyCreated() {
        if (createdAt == null) return false;
        return createdAt.isAfter(LocalDateTime.now().minusHours(1));
    }
    
    public String getShortMessage() {
        if (message == null) return "";
        return message.length() > 100 ? message.substring(0, 97) + "..." : message;
    }
    
    public long getDeliveryTimeMinutes() {
        if (createdAt == null || deliveredAt == null) return -1;
        return java.time.Duration.between(createdAt, deliveredAt).toMinutes();
    }
    
    public String getFormattedDeliveryTime() {
        long minutes = getDeliveryTimeMinutes();
        if (minutes < 0) return "Not delivered";
        if (minutes < 60) return minutes + " min";
        return (minutes / 60) + "h " + (minutes % 60) + "m";
    }
}
