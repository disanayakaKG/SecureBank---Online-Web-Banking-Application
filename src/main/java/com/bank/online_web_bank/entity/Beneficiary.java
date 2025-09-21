package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.bank.online_web_bank.enums.BeneficiaryStatus;
import com.bank.online_web_bank.enums.BeneficiaryType;

import java.time.LocalDateTime;

@Entity
@Table(name = "beneficiaries", 
       indexes = {
           @Index(name = "idx_beneficiary_account", columnList = "beneficiaryAccountNumber"),
           @Index(name = "idx_user_id", columnList = "user_id"),
           @Index(name = "idx_beneficiary_status", columnList = "status")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class Beneficiary {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long beneficiaryId;
    
    // Owner of the beneficiary (the user who added this beneficiary)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;
    
    // Beneficiary details
    @Column(name = "beneficiary_name", nullable = false, length = 100)
    private String beneficiaryName;
    
    @Column(name = "beneficiary_account_number", nullable = false, length = 20)
    private String beneficiaryAccountNumber;
    
    @Column(name = "bank_name", nullable = false, length = 100)
    private String bankName;
    
    @Column(name = "bank_code", length = 10)
    private String bankCode; // For routing purposes
    
    @Column(name = "branch_name", length = 100)
    private String branchName;
    
    // Type and status
    @Enumerated(EnumType.STRING)
    @Column(name = "beneficiary_type", nullable = false)
    @Builder.Default
    private BeneficiaryType beneficiaryType = BeneficiaryType.EXTERNAL;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private BeneficiaryStatus status = BeneficiaryStatus.ACTIVE;
    
    // Optional fields
    @Column(name = "nickname", length = 50)
    private String nickname; // Friendly name for the beneficiary
    
    @Column(name = "email", length = 100)
    private String email;
    
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes; // Additional notes about the beneficiary
    
    // Audit fields
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt; // When last transaction was made to this beneficiary
    
    // Helper methods for status management
    public boolean isActive() {
        return BeneficiaryStatus.ACTIVE.equals(this.status);
    }
    
    public boolean isInactive() {
        return BeneficiaryStatus.INACTIVE.equals(this.status);
    }
    
    public boolean isPending() {
        return BeneficiaryStatus.PENDING_VERIFICATION.equals(this.status);
    }
    
    public boolean isBlocked() {
        return BeneficiaryStatus.BLOCKED.equals(this.status);
    }
    
    public void activate() {
        this.status = BeneficiaryStatus.ACTIVE;
    }
    
    public void deactivate() {
        this.status = BeneficiaryStatus.INACTIVE;
    }
    
    public void block() {
        this.status = BeneficiaryStatus.BLOCKED;
    }
    
    // Helper methods for type management
    public boolean isExternal() {
        return BeneficiaryType.EXTERNAL.equals(this.beneficiaryType);
    }
    
    public boolean isInternal() {
        return BeneficiaryType.INTERNAL.equals(this.beneficiaryType);
    }
    
    // Utility methods
    public boolean canReceiveTransfer() {
        return isActive() && (isExternal() || isInternal());
    }
    
    public void updateLastUsed() {
        this.lastUsedAt = LocalDateTime.now();
    }
    
    public String getDisplayName() {
        return nickname != null && !nickname.trim().isEmpty() ? nickname : beneficiaryName;
    }
    
    public boolean hasContactInfo() {
        return (email != null && !email.trim().isEmpty()) || 
               (phoneNumber != null && !phoneNumber.trim().isEmpty());
    }
    
    public String getFullBankDetails() {
        StringBuilder details = new StringBuilder();
        details.append(bankName);
        if (branchName != null && !branchName.trim().isEmpty()) {
            details.append(" - ").append(branchName);
        }
        if (bankCode != null && !bankCode.trim().isEmpty()) {
            details.append(" (").append(bankCode).append(")");
        }
        return details.toString();
    }
}