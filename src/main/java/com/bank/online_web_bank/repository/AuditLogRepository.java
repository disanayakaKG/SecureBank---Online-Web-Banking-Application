package com.bank.online_web_bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.online_web_bank.entity.AuditLog;
import com.bank.online_web_bank.entity.User;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    // Find audit logs by user
    List<AuditLog> findByUserOrderByTimestampDesc(User user);
    List<AuditLog> findByUserAndTimestampBetween(User user, java.time.LocalDateTime start, java.time.LocalDateTime end);
    
    // Find by action types
    List<AuditLog> findByActionContainingIgnoreCase(String action);
    List<AuditLog> findByActionInOrderByTimestampDesc(List<String> actions);
    
    // Find by timestamp ranges
    List<AuditLog> findByTimestampBetweenOrderByTimestampDesc(java.time.LocalDateTime start, java.time.LocalDateTime end);
    List<AuditLog> findByTimestampAfterOrderByTimestampDesc(java.time.LocalDateTime timestamp);
    List<AuditLog> findByTimestampBeforeOrderByTimestampDesc(java.time.LocalDateTime timestamp);
    
    // Paginated queries
    org.springframework.data.domain.Page<AuditLog> findAllByOrderByTimestampDesc(org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<AuditLog> findByUserOrderByTimestampDesc(User user, org.springframework.data.domain.Pageable pageable);
    
    // Top N queries
    List<AuditLog> findTop10ByOrderByTimestampDesc();
    List<AuditLog> findTop50ByOrderByTimestampDesc();
    List<AuditLog> findTop100ByOrderByTimestampDesc();
    
    // Aggregate queries
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(a) FROM AuditLog a WHERE a.user = :user")
    Long countByUser(@org.springframework.data.repository.query.Param("user") User user);
    
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(a) FROM AuditLog a WHERE a.action = :action")
    Long countByAction(@org.springframework.data.repository.query.Param("action") String action);
    
    // Find all ordered by timestamp
    List<AuditLog> findAllByOrderByTimestampDesc();
    List<AuditLog> findAllByOrderByTimestampAsc();
    
    // Complex search queries
    @org.springframework.data.jpa.repository.Query("SELECT a FROM AuditLog a WHERE " +
            "(:user IS NULL OR a.user = :user) AND " +
            "(:action IS NULL OR LOWER(a.action) LIKE LOWER(CONCAT('%', :action, '%'))) AND " +
            "(:startDate IS NULL OR a.timestamp >= :startDate) AND " +
            "(:endDate IS NULL OR a.timestamp <= :endDate) " +
            "ORDER BY a.timestamp DESC")
    List<AuditLog> findWithFilters(@org.springframework.data.repository.query.Param("user") User user,
                                   @org.springframework.data.repository.query.Param("action") String action,
                                   @org.springframework.data.repository.query.Param("startDate") java.time.LocalDateTime startDate,
                                   @org.springframework.data.repository.query.Param("endDate") java.time.LocalDateTime endDate);
}