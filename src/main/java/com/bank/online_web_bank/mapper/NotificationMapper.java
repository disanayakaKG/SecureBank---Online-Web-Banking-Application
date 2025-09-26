package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.dto.response.NotificationResponse;
import com.bank.online_web_bank.entity.Notification;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.NotificationType;
import com.bank.online_web_bank.enums.NotificationChannel;
import com.bank.online_web_bank.enums.NotificationStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * NotificationMapper - Simple mapper for notification operations
 * University Level Implementation for Sri Lankan banking system
 */
public class NotificationMapper {
    
    // Notification entity → NotificationResponse
    public static NotificationResponse toResponse(Notification notification) {
        if (notification == null) {
            return null;
        }
        
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .channel(notification.getChannel())
                .status(notification.getStatus())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .sentAt(notification.getSentAt())
                .deliveredAt(notification.getDeliveredAt())
                .failedAt(notification.getFailedAt())
                .failureReason(notification.getFailureReason())
                .retryCount(notification.getRetryCount())
                .priority(notification.getPriority())
                .userId(notification.getUser().getUserId())
                .userEmail(notification.getUser().getEmail())
                .build();
    }
    
    // Notification entity → Map (for simple JSON responses)
    public static Map<String, Object> toMap(Notification notification) {
        if (notification == null) {
            return null;
        }
        
        Map<String, Object> map = new HashMap<>();
        map.put("notificationId", notification.getNotificationId());
        map.put("title", notification.getTitle());
        map.put("message", notification.getMessage());
        map.put("type", notification.getType().getDisplayName());
        map.put("channel", notification.getChannel().getDisplayName());
        map.put("status", notification.getStatus().getDisplayName());
        map.put("isRead", notification.getIsRead());
        map.put("createdAt", notification.getCreatedAt());
        map.put("readAt", notification.getReadAt());
        map.put("priority", notification.getPriority());
        map.put("ageInMinutes", notification.getAgeInMinutes());
        return map;
    }
    
    // Convert list of notifications to responses
    public static List<NotificationResponse> toResponseList(List<Notification> notifications) {
        if (notifications == null) {
            return null;
        }
        
        return notifications.stream()
                .map(NotificationMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // Convert list of notifications to maps
    public static List<Map<String, Object>> toMapList(List<Notification> notifications) {
        if (notifications == null) {
            return null;
        }
        
        return notifications.stream()
                .map(NotificationMapper::toMap)
                .collect(Collectors.toList());
    }
    
    // Create notification from simple parameters
    public static Notification createNotification(User user, String title, String message, 
                                                NotificationType type, NotificationChannel channel) {
        return Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .channel(channel)
                .status(NotificationStatus.PENDING)
                .isRead(false)
                .priority(type.getDefaultPriority())
                .retryCount(0)
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    // Create summary response for dashboard
    public static Map<String, Object> toSummary(Notification notification) {
        if (notification == null) {
            return null;
        }
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("id", notification.getNotificationId());
        summary.put("title", notification.getTitle());
        summary.put("type", notification.getType().getDisplayName());
        summary.put("isRead", notification.getIsRead());
        summary.put("createdAt", notification.getCreatedAt());
        summary.put("priority", notification.getPriority());
        return summary;
    }
    
    // Create notification statistics
    public static Map<String, Object> createStatistics(List<Notification> notifications) {
        if (notifications == null || notifications.isEmpty()) {
            return createEmptyStatistics();
        }
        
        Map<String, Object> stats = new HashMap<>();
        
        long totalCount = notifications.size();
        long unreadCount = notifications.stream().filter(n -> !n.getIsRead()).count();
        long readCount = totalCount - unreadCount;
        
        Map<String, Long> typeStats = notifications.stream()
                .collect(Collectors.groupingBy(
                    n -> n.getType().getDisplayName(),
                    Collectors.counting()
                ));
        
        Map<String, Long> channelStats = notifications.stream()
                .collect(Collectors.groupingBy(
                    n -> n.getChannel().getDisplayName(),
                    Collectors.counting()
                ));
        
        stats.put("totalCount", totalCount);
        stats.put("unreadCount", unreadCount);
        stats.put("readCount", readCount);
        stats.put("readPercentage", totalCount > 0 ? (readCount * 100.0 / totalCount) : 0);
        stats.put("typeBreakdown", typeStats);
        stats.put("channelBreakdown", channelStats);
        
        return stats;
    }
    
    // Create empty statistics
    public static Map<String, Object> createEmptyStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", 0);
        stats.put("unreadCount", 0);
        stats.put("readCount", 0);
        stats.put("readPercentage", 0);
        stats.put("typeBreakdown", new HashMap<>());
        stats.put("channelBreakdown", new HashMap<>());
        return stats;
    }
    
    // Helper method to format notification for email
    public static Map<String, String> toEmailFormat(Notification notification) {
        Map<String, String> emailData = new HashMap<>();
        emailData.put("subject", notification.getTitle());
        emailData.put("body", notification.getMessage());
        emailData.put("recipientEmail", notification.getUser().getEmail());
        emailData.put("recipientName", notification.getUser().getFullName());
        emailData.put("type", notification.getType().getDisplayName());
        return emailData;
    }
    
    // Helper method to format notification for SMS
    public static Map<String, String> toSMSFormat(Notification notification) {
        Map<String, String> smsData = new HashMap<>();
        smsData.put("phoneNumber", notification.getUser().getPhoneNumber());
        smsData.put("message", notification.getTitle() + ": " + notification.getMessage());
        smsData.put("recipientName", notification.getUser().getFullName());
        return smsData;
    }
    
    // Helper method to create notification preferences map
    public static Map<String, Boolean> createDefaultPreferences() {
        Map<String, Boolean> preferences = new HashMap<>();
        preferences.put("EMAIL_TRANSACTION", true);
        preferences.put("SMS_TRANSACTION", true);
        preferences.put("EMAIL_SECURITY", true);
        preferences.put("SMS_SECURITY", true);
        preferences.put("EMAIL_PROMOTIONAL", false);
        preferences.put("SMS_PROMOTIONAL", false);
        preferences.put("PUSH_NOTIFICATIONS", true);
        preferences.put("IN_APP_NOTIFICATIONS", true);
        return preferences;
    }
    
    // Helper method to determine notification priority based on type and content
    public static int calculatePriority(NotificationType type, String message) {
        int basePriority = type.getDefaultPriority();
        
        // Increase priority for urgent keywords
        if (message != null) {
            String lowerMessage = message.toLowerCase();
            if (lowerMessage.contains("urgent") || lowerMessage.contains("immediate")) {
                basePriority = Math.min(10, basePriority + 2);
            } else if (lowerMessage.contains("alert") || lowerMessage.contains("warning")) {
                basePriority = Math.min(10, basePriority + 1);
            }
        }
        
        return basePriority;
    }
    
    // Helper method to format notification age
    public static String formatAge(Notification notification) {
        if (notification == null || notification.getCreatedAt() == null) {
            return "Unknown";
        }
        
        long minutes = notification.getAgeInMinutes();
        
        if (minutes < 60) {
            return minutes + " minutes ago";
        } else if (minutes < 24 * 60) {
            return (minutes / 60) + " hours ago";
        } else {
            return (minutes / (24 * 60)) + " days ago";
        }
    }
    
    // Helper method to check if notification should be sent via channel
    public static boolean shouldSendViaChannel(Notification notification, NotificationChannel channel) {
        if (notification == null || channel == null) {
            return false;
        }
        
        // High priority notifications should be sent via all channels
        if (notification.isHighPriority()) {
            return true;
        }
        
        // Check if the notification type is suitable for the channel
        switch (channel) {
            case SMS:
                return notification.getType().isSecurityRelated() || 
                       notification.getType().isTransactionRelated();
            case EMAIL:
                return !notification.getType().isPromotional() || 
                       notification.getType().isSystemMessage();
            case PUSH:
                return notification.getType().requiresImmediate();
            case IN_APP:
                return true; // All notifications can be in-app
            default:
                return false;
        }
    }
}
