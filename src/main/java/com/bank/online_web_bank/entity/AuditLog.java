package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;


@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String action;

    @Column(columnDefinition = "TEXT")
    private String details;

    @CreationTimestamp
    private LocalDateTime timestamp;

    private String ipAddress;

    public String getFormattedTimestamp() {
        if (timestamp == null) {
            return "";
        }
        return timestamp.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss"));
    }

    // Helper method to create an audit log entry
    public static AuditLog createLog(User user, String action, String details, String ipAddress) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setAction(action);
        log.setDetails(details);
        log.setIpAddress(ipAddress);
        return log;
    }

    // Helper method to check if the log has user information
    public boolean hasUser() {
        return user != null;
    }

    // Helper method to get user email or "System" if no user
    public String getUserIdentifier() {
        return user != null ? user.getEmail() : "System";
    }

    // Helper method to check if details are present
    public boolean hasDetails() {
        return details != null && !details.trim().isEmpty();
    }

    // Helper method to get summary of the audit log
    public String getSummary() {
        return String.format("%s - %s by %s", 
            getFormattedTimestamp(), 
            action, 
            getUserIdentifier());
    }
}