package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import com.bank.online_web_bank.enums.NotificationType;
import com.bank.online_web_bank.enums.NotificationChannel;
import com.bank.online_web_bank.enums.NotificationStatus;

import java.time.LocalDateTime;

/**
 * Notification Entity - University Level Implementation
 * Stores in-app notifications and delivery tracking
 */
@Entity
@Table(name = "notifications", 
       indexes = {
           @Index(name = "idx_user_id", columnList = "user_id"),
           @Index(name = "idx_is_read", columnList = "isRead"),
           @Index(name = "idx_created_at", columnList = "createdAt"),
           @Index(name = "idx_notification_type", columnList = "type")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notificationId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;
    
    @Column(name = "title", nullable = false, length = 200)
    private String title;
    
    @Column(name = "message", columnDefinition = "TEXT", nullable = false)
    private String message;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationType type;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    @Builder.Default
    private NotificationChannel channel = NotificationChannel.IN_APP;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private NotificationStatus status = NotificationStatus.PENDING;
    
    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean isRead = false;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "read_at")
    private LocalDateTime readAt;
    
    @Column(name = "sent_at")
    private LocalDateTime sentAt;
    
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @Column(name = "failed_at")
    private LocalDateTime failedAt;
    
    @Column(name = "failure_reason", length = 500)
    private String failureReason;
    
    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;
    
    @Column(name = "priority")
    @Builder.Default
    private Integer priority = 5; // 1-10 scale
    
    // Business methods
    public boolean isUnread() {
        return !Boolean.TRUE.equals(isRead);
    }
    
    public boolean isPending() {
        return NotificationStatus.PENDING.equals(status);
    }
    
    public boolean isSent() {
        return NotificationStatus.SENT.equals(status);
    }
    
    public boolean isDelivered() {
        return NotificationStatus.DELIVERED.equals(status);
    }
    
    public boolean isFailed() {
        return NotificationStatus.FAILED.equals(status);
    }
    
    public void markAsRead() {
        this.isRead = true;
        this.readAt = LocalDateTime.now();
    }
    
    public void markAsSent() {
        this.status = NotificationStatus.SENT;
        this.sentAt = LocalDateTime.now();
    }
    
    public void markAsDelivered() {
        this.status = NotificationStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
    }
    
    public void markAsFailed(String reason) {
        this.status = NotificationStatus.FAILED;
        this.failedAt = LocalDateTime.now();
        this.failureReason = reason;
        this.retryCount++;
    }
    
    public boolean canRetry() {
        return isFailed() && retryCount < 3;
    }
    
    public boolean isHighPriority() {
        return priority >= 7;
    }
    
    public long getAgeInMinutes() {
        return java.time.Duration.between(createdAt, LocalDateTime.now()).toMinutes();
    }
}
