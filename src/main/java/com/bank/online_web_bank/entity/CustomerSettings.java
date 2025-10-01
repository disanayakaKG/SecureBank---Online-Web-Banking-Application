package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long settingsId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Current transaction limits
    @Column(name = "daily_transaction_limit", precision = 15, scale = 2)
    private BigDecimal dailyTransactionLimit;

    @Column(name = "per_transaction_limit", precision = 15, scale = 2)
    private BigDecimal perTransactionLimit;

    @Column(name = "monthly_transaction_limit", precision = 15, scale = 2)
    private BigDecimal monthlyTransactionLimit;

    // Requested limits (pending approval)
    @Column(name = "requested_daily_limit", precision = 15, scale = 2)
    private BigDecimal requestedDailyLimit;

    @Column(name = "requested_per_transaction_limit", precision = 15, scale = 2)
    private BigDecimal requestedPerTransactionLimit;

    @Column(name = "requested_monthly_limit", precision = 15, scale = 2)
    private BigDecimal requestedMonthlyLimit;

    // Request status
    @Enumerated(EnumType.STRING)
    @Column(name = "request_status")
    private RequestStatus requestStatus;

    @Column(name = "request_reason", length = 500)
    private String requestReason;

    @Column(name = "request_date")
    private LocalDateTime requestDate;

    @Column(name = "approved_by")
    private Long approvedBy; // Manager ID

    @Column(name = "approval_date")
    private LocalDateTime approvalDate;

    @Column(name = "approval_comments", length = 500)
    private String approvalComments;

    // Notification preferences
    @Builder.Default
    @Column(name = "sms_notifications")
    private Boolean smsNotifications = true;

    @Builder.Default
    @Column(name = "email_notifications")
    private Boolean emailNotifications = true;

    @Builder.Default
    @Column(name = "transaction_alerts")
    private Boolean transactionAlerts = true;

    // Security settings
    @Builder.Default
    @Column(name = "two_factor_enabled")
    private Boolean twoFactorEnabled = false;

    @Builder.Default
    @Column(name = "auto_logout_minutes")
    private Integer autoLogoutMinutes = 30;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum RequestStatus {
        NONE("No Request"),
        PENDING("Pending Approval"),
        APPROVED("Approved"),
        REJECTED("Rejected"),
        EXPIRED("Expired");

        private final String displayName;

        RequestStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Helper methods
    public boolean hasActiveLimitRequest() {
        return requestStatus == RequestStatus.PENDING;
    }

    public boolean canRequestLimitIncrease() {
        // Allow new requests when no request exists, rejected, expired, or approved
        // When approved, user can submit new request to update their limits further
        return requestStatus == null || requestStatus == RequestStatus.NONE || 
               requestStatus == RequestStatus.REJECTED || requestStatus == RequestStatus.EXPIRED ||
               requestStatus == RequestStatus.APPROVED;
    }

    public void applyApprovedLimits() {
        if (requestStatus == RequestStatus.APPROVED) {
            if (requestedDailyLimit != null) {
                this.dailyTransactionLimit = requestedDailyLimit;
            }
            if (requestedPerTransactionLimit != null) {
                this.perTransactionLimit = requestedPerTransactionLimit;
            }
            if (requestedMonthlyLimit != null) {
                this.monthlyTransactionLimit = requestedMonthlyLimit;
            }
            
            // Clear request data but keep APPROVED status
            this.requestedDailyLimit = null;
            this.requestedPerTransactionLimit = null;
            this.requestedMonthlyLimit = null;
            // Keep requestStatus as APPROVED for record keeping
        }
    }
}