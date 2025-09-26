package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.bank.online_web_bank.enums.LoanStatus;
import com.bank.online_web_bank.enums.LoanType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans", 
    indexes = {
        @Index(name = "idx_loan_number", columnList = "loanNumber"),
        @Index(name = "idx_customer_id", columnList = "customerId"),
        @Index(name = "idx_loan_status", columnList = "status"),
        @Index(name = "idx_loan_type", columnList = "loanType")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Loan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long loanId;
    
    @Column(name = "loan_number", unique = true, nullable = false, length = 20)
    private String loanNumber; // LN2025001, LN2025002
    
    @Column(name = "customer_id", nullable = false)
    private Long customerId; // Reference to User entity
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_product_id", nullable = false)
    private LoanProduct loanProduct;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "loan_type", nullable = false)
    private LoanType loanType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private LoanStatus status = LoanStatus.PENDING;
    
    // Financial details
    @Column(name = "principal_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal principalAmount;
    
    @Column(name = "interest_rate", precision = 5, scale = 2, nullable = false)
    private BigDecimal interestRate; // Rate when loan was created
    
    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;
    
    @Column(name = "emi_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal emiAmount;
    
    @Column(name = "remaining_balance", precision = 15, scale = 2, nullable = false)
    private BigDecimal remainingBalance;
    
    @Column(name = "total_interest", precision = 15, scale = 2)
    private BigDecimal totalInterest;
    
    // Application details
    @Column(name = "purpose", length = 500)
    private String purpose;
    
    @Column(name = "monthly_income", precision = 15, scale = 2)
    private BigDecimal monthlyIncome;
    
    // Approval workflow
    @Column(name = "approved_by_id")
    private Long approvedById; // Staff user ID
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;
    
    // Disbursement tracking
    @Column(name = "disbursed_at")
    private LocalDate disbursedAt;
    
    @Column(name = "disbursement_account_id")
    private Long disbursementAccountId;
    
    // Payment tracking
    @Column(name = "next_emi_date")
    private LocalDate nextEmiDate;
    
    @Column(name = "last_payment_date")
    private LocalDate lastPaymentDate;
    
    @Column(name = "payments_made")
    @Builder.Default
    private Integer paymentsMade = 0;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Business methods
    public boolean isPending() {
     return status == LoanStatus.PENDING;
    }
    
    public boolean isApproved() {
     return status == LoanStatus.APPROVED;
    }
    
    public boolean isActive() {
     return status == LoanStatus.ACTIVE;
    }
    
    public boolean isCompleted() {
     return status == LoanStatus.COMPLETED;
    }
    
    public boolean canBeDisbursed() {
     return status == LoanStatus.APPROVED;
    }
    
    public boolean requiresPayments() {
     return status == LoanStatus.ACTIVE;
    }
    
    public void approve(Long approvedBy) {
     this.status = LoanStatus.APPROVED;
     this.approvedById = approvedBy;
     this.approvedAt = LocalDateTime.now();
     this.rejectionReason = null;
    }
    
    public void reject(String reason) {
     this.status = LoanStatus.REJECTED;
     this.rejectionReason = reason;
    }
    
    public void activate() {
     this.status = LoanStatus.ACTIVE;
     this.disbursedAt = LocalDate.now();
    }
    
    public void recordPayment(BigDecimal amount) {
     this.remainingBalance = this.remainingBalance.subtract(amount);
     this.lastPaymentDate = LocalDate.now();
     this.paymentsMade++;
     
     // Calculate next EMI date
     this.nextEmiDate = LocalDate.now().plusMonths(1);
     
     // Check if loan is completed
     if (this.remainingBalance.compareTo(BigDecimal.ZERO) <= 0) {
         this.status = LoanStatus.COMPLETED;
     }
    }

    public void setDisbursedAt(LocalDateTime disbursementDateTime) {
     this.disbursedAt = disbursementDateTime.toLocalDate();
     this.status = LoanStatus.ACTIVE;
    }

    public String getLoanReference() {
     return this.loanNumber;
    }

    public BigDecimal getRequestedAmount() {
     return this.principalAmount;
    }

    public LocalDateTime getApplicationDate() {
     return this.createdAt;
    }

    public BigDecimal getApprovedAmount() {
     return this.principalAmount;
    }

    public Integer getTermMonths() {
     return this.tenureMonths;
    }

    public BigDecimal getMonthlyPayment() {
     return this.emiAmount;
    }
}
