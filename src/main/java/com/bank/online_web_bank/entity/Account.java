package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.bank.online_web_bank.enums.AccountStatus;
import com.bank.online_web_bank.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts", 
       indexes = {
           @Index(name = "idx_account_number", columnList = "accountNumber"),
           @Index(name = "idx_user_id", columnList = "user_id"),
           @Index(name = "idx_account_status", columnList = "status"),
           @Index(name = "idx_account_type", columnList = "accountType")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accountId;

    @Column(name = "account_number", unique = true, nullable = false, length = 20)
    private String accountNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Column(precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "available_balance", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AccountStatus status = AccountStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    public Account(User user, AccountType accountType, String accountNumber) {
        this.user = user;
        this.accountType = accountType;
        this.accountNumber = accountNumber;
        this.balance = BigDecimal.ZERO;
        this.availableBalance = BigDecimal.ZERO;
        this.status = AccountStatus.ACTIVE;
    }

    // Helper methods for account operations
    public boolean isActive() {
        return this.status == AccountStatus.ACTIVE;
    }

    public boolean isClosed() {
        return this.status == AccountStatus.CLOSED;
    }

    public boolean isSuspended() {
        return this.status == AccountStatus.SUSPENDED;
    }

    public boolean canDebit(BigDecimal amount) {
        return isActive() && availableBalance.compareTo(amount) >= 0;
    }

    public boolean canCredit() {
        return isActive();
    }

    public void debit(BigDecimal amount) {
        if (!canDebit(amount)) {
            throw new IllegalStateException("Cannot debit account: insufficient funds or account not active");
        }
        this.balance = this.balance.subtract(amount);
        this.availableBalance = this.availableBalance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        if (!canCredit()) {
            throw new IllegalStateException("Cannot credit account: account not active");
        }
        this.balance = this.balance.add(amount);
        this.availableBalance = this.availableBalance.add(amount);
    }

    public boolean isSavingsAccount() {
        return this.accountType == AccountType.SAVINGS;
    }

    public boolean hasInsufficientFunds(BigDecimal amount) {
        return availableBalance.compareTo(amount) < 0;
    }

}