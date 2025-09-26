package com.bank.online_web_bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.Notification;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.NotificationType;
import com.bank.online_web_bank.enums.NotificationChannel;
import com.bank.online_web_bank.enums.NotificationStatus;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // User-based queries
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    List<Notification> findByUserAndIsReadOrderByCreatedAtDesc(User user, Boolean isRead);
    List<Notification> findTop10ByUserOrderByCreatedAtDesc(User user);
    
    // Status-based queries
    List<Notification> findByStatusOrderByCreatedAtDesc(NotificationStatus status);
    List<Notification> findByStatusAndCreatedAtBeforeOrderByCreatedAtDesc(NotificationStatus status, LocalDateTime cutoffDate);
    
    // Type-based queries
    List<Notification> findByTypeOrderByCreatedAtDesc(NotificationType type);
    List<Notification> findByTypeAndUserOrderByCreatedAtDesc(NotificationType type, User user);
    
    // Channel-based queries
    List<Notification> findByChannelOrderByCreatedAtDesc(NotificationChannel channel);
    List<Notification> findByChannelAndStatusOrderByCreatedAtDesc(NotificationChannel channel, NotificationStatus status);
    
    // Priority-based queries
    List<Notification> findByPriorityGreaterThanEqualOrderByPriorityDescCreatedAtDesc(Integer priority);
    
    // Failed notifications for retry
    List<Notification> findByStatusAndRetryCountLessThanOrderByCreatedAtDesc(NotificationStatus status, Integer maxRetries);
    
    // Date range queries
    @Query("SELECT n FROM Notification n WHERE n.createdAt BETWEEN :startDate AND :endDate ORDER BY n.createdAt DESC")
    List<Notification> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Statistics
    long countByUser(User user);
    long countByUserAndIsRead(User user, Boolean isRead);
    long countByStatus(NotificationStatus status);
    long countByType(NotificationType type);
    long countByChannel(NotificationChannel channel);
    
    // Cleanup queries
    List<Notification> findByCreatedAtBeforeAndStatus(LocalDateTime cutoffDate, NotificationStatus status);
    
    @Query("DELETE FROM Notification n WHERE n.createdAt < :cutoffDate AND n.status = :status")
    void deleteOldNotifications(@Param("cutoffDate") LocalDateTime cutoffDate, @Param("status") NotificationStatus status);
}
