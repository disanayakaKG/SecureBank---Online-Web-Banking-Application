package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.bank.online_web_bank.enums.TransactionStatus;
import com.bank.online_web_bank.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction Entity - Following your existing business logic
 * 
 * Core transaction entity for all banking operations
 * University level implementation with Sri Lankan banking context
 */
@Entity
@Table(name = "transactions", 
       indexes = {
           @Index(name = "idx_transaction_reference", columnList = "transactionReference"),
           @Index(name = "idx_from_account", columnList = "from_account_id"),
           @Index(name = "idx_to_account", columnList = "to_account_id"),
           @Index(name = "idx_transaction_status", columnList = "status"),
           @Index(name = "idx_transaction_type", columnList = "transactionType"),
           @Index(name = "idx_transaction_date", columnList = "createdAt"),
           @Index(name = "idx_processed_date", columnList = "processedAt")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;
    
    // Unique transaction reference (matches your existing logic)
    @Column(name = "transaction_reference", unique = true, nullable = false, length = 30)
    private String transactionReference; // TXN001, TR001, etc.
    
    // Account relationships (matches your repository queries)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    @ToString.Exclude
    private Account fromAccount; // Source account (for debits)
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    @ToString.Exclude
    private Account toAccount; // Destination account (for credits)
    
    // Transaction details
    @Column(name = "amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal amount; // Transaction amount in LKR
    
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private TransactionStatus status = TransactionStatus.PENDING;
    
    @Column(name = "description", length = 500)
    private String description; // Transaction purpose/description
    
    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks; // Additional notes or failure reasons
    
    // Fee and charges
    @Column(name = "transaction_fee", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal transactionFee = BigDecimal.ZERO;
    
    @Column(name = "service_charge", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal serviceCharge = BigDecimal.ZERO;
    
    @Column(name = "total_amount", precision = 15, scale = 2)
    private BigDecimal totalAmount; // Amount + fees
    
    // Balance tracking (for account statements)
    @Column(name = "from_account_balance", precision = 15, scale = 2)
    private BigDecimal fromAccountBalance; // Balance after debit
    
    @Column(name = "to_account_balance", precision = 15, scale = 2)
    private BigDecimal toAccountBalance; // Balance after credit
    
    // Processing details
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "processed_at")
    private LocalDateTime processedAt; // When transaction was completed
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Staff and processing information
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "initiated_by")
    @ToString.Exclude
    private User initiatedBy; // User who initiated the transaction
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by")
    @ToString.Exclude
    private User processedBy; // Staff who processed/approved the transaction
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    @ToString.Exclude
    private User approvedBy; // For transactions requiring approval
    
    // External references (for inter-bank or third-party transactions)
    @Column(name = "external_reference", length = 100)
    private String externalReference; // Bank reference number
    
    @Column(name = "beneficiary_account", length = 30)
    private String beneficiaryAccount; // External account number
    
    @Column(name = "beneficiary_name", length = 100)
    private String beneficiaryName; // External beneficiary name
    
    @Column(name = "beneficiary_bank", length = 100)
    private String beneficiaryBank; // External bank name
    
    // Channel and device information
    @Column(name = "transaction_channel", length = 20)
    @Builder.Default
    private String transactionChannel = "ONLINE"; // ONLINE, ATM, BRANCH, MOBILE
    
    @Column(name = "device_info", length = 200)
    private String deviceInfo; // Device/browser information
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress; // Client IP address
    
    @Column(name = "location_info", length = 100)
    private String locationInfo; // Transaction location (for ATM/branch)
    
    // Reversal and correction tracking
    @Column(name = "is_reversal", nullable = false)
    @Builder.Default
    private Boolean isReversal = false; // If this is a reversal transaction
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_transaction_id")
    @ToString.Exclude
    private Transaction originalTransaction; // Original transaction being reversed
    
    @Column(name = "reversal_reason", length = 500)
    private String reversalReason; // Reason for reversal
    
    // Helper methods for business logic

    public boolean isPending() {
        return TransactionStatus.PENDING.equals(this.status);
    }

    public boolean isCompleted() {
        return TransactionStatus.COMPLETED.equals(this.status);
    }

    public boolean isFailed() {
        return TransactionStatus.FAILED.equals(this.status);
    }
    public boolean isCancelled() {
        return TransactionStatus.CANCELLED.equals(this.status);
    }
    public BigDecimal getTotalDebitAmount() {
        return amount.add(transactionFee).add(serviceCharge);
    }

    public boolean requiresApproval() {
        return amount.compareTo(new BigDecimal("100000")) > 0; // Above 100,000 LKR
    }

    public boolean isExternalTransfer() {
        return beneficiaryAccount != null && beneficiaryBank != null;
    }

    public boolean isInternalTransfer() {
        return fromAccount != null && toAccount != null && !isExternalTransfer();
    }

    public String getTransactionSummary() {
        return String.format("%s - %s LKR %s [%s]", 
                            transactionReference, 
                            transactionType, 
                            amount, 
                            status);
    }
    public boolean isReversal() {
        return Boolean.TRUE.equals(this.isReversal);
    }
    public boolean isProcessing() {
        return TransactionStatus.PROCESSING.equals(this.status);
    }
    public boolean isApproved() {
        return TransactionStatus.REQUIRES_APPROVAL.equals(this.status);
    }

    @PrePersist
    public void calculateTotalAmount() {
        if (totalAmount == null) {
            totalAmount = amount.add(transactionFee).add(serviceCharge);
        }
    }

    @PreUpdate
    public void updateProcessedTime() {
        if (isCompleted() && processedAt == null) {
            processedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return this.transactionId;
    }
}