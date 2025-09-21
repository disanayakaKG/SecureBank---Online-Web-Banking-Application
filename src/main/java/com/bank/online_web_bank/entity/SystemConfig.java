package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.bank.online_web_bank.enums.ConfigCategory;
import com.bank.online_web_bank.enums.ConfigStatus;
import com.bank.online_web_bank.enums.ConfigType;

import java.time.LocalDateTime;

/**
 * SystemConfig Entity - University Level Banking System
 * Manages all system configurations with approval workflow
 */
@Entity
@Table(name = "system_configs", 
       indexes = {
           @Index(name = "idx_config_key", columnList = "configKey"),
           @Index(name = "idx_config_type", columnList = "configType"),
           @Index(name = "idx_config_status", columnList = "status")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long configId;
    
    @Column(name = "config_key", unique = true, nullable = false, length = 100)
    private String configKey; // HOME_LOAN_INTEREST_RATE, DAILY_TRANSFER_LIMIT
    
    @Column(name = "config_value", nullable = false, length = 500)
    private String configValue; // 8.5, 50000.00
    
    @Enumerated(EnumType.STRING)
    @Column(name = "config_type", nullable = false)
    private ConfigType configType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "config_category", nullable = false)
    private ConfigCategory category;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private ConfigStatus status = ConfigStatus.ACTIVE;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "display_name", length = 200)
    private String displayName;
    
    @Column(name = "old_value", length = 500)
    private String oldValue; // Previous value for audit trail
    
    @Column(name = "effective_date")
    private LocalDateTime effectiveDate;
    
    @Column(name = "updated_by_id")
    private Long updatedBy; // User ID who made the change
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Business methods
    public boolean isActive() {
        return status == ConfigStatus.ACTIVE;
    }
    
    public boolean needsApproval() {
        return status == ConfigStatus.PENDING;
    }
    
    public void activate() {
        this.status = ConfigStatus.ACTIVE;
        this.effectiveDate = LocalDateTime.now();
    }
    
    public void archive() {
        this.status = ConfigStatus.ARCHIVED;
    }
}