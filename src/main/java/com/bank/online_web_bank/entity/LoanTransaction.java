package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * LoanTransaction Entity - University Level Banking System
 * Tracks all loan-related financial transactions
 */
@Entity
@Table(name = "loan_transactions", 
       indexes = {
           @Index(name = "idx_loan_id", columnList = "loanId"),
           @Index(name = "idx_transaction_type", columnList = "transactionType"),
           @Index(name = "idx_reference_number", columnList = "referenceNumber"),
           @Index(name = "idx_transaction_date", columnList = "transactionDate")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanTransaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;
    
    @Column(name = "reference_number", unique = true, nullable = false, length = 30)
    private String referenceNumber; // LT2025001, EMI2025001
    
    @Column(name = "loan_id", nullable = false)
    private Long loanId; // Reference to Loan entity
    
    @Column(name = "transaction_type", nullable = false, length = 20)
    private String transactionType; // EMI_PAYMENT, DISBURSEMENT, PENALTY, PREPAYMENT
    
    @Column(name = "amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;
    
    @Column(name = "principal_component", precision = 15, scale = 2)
    private BigDecimal principalComponent; // Principal portion of EMI
    
    @Column(name = "interest_component", precision = 15, scale = 2)
    private BigDecimal interestComponent; // Interest portion of EMI
    
    @Column(name = "penalty_amount", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal penaltyAmount = BigDecimal.ZERO;
    
    @Column(name = "outstanding_balance", precision = 15, scale = 2)
    private BigDecimal outstandingBalance; // Balance after this transaction
    
    @Column(name = "emi_number")
    private Integer emiNumber; // EMI sequence number
    
    @Column(name = "payment_method", length = 50)
    private String paymentMethod; // ONLINE, CASH, CHEQUE, BANK_TRANSFER
    
    @Column(name = "from_account_id")
    private Long fromAccountId; // Customer account for payments
    
    @Column(name = "to_account_id")
    private Long toAccountId; // Bank account for disbursements
    
    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "COMPLETED"; // PENDING, COMPLETED, FAILED, REVERSED
    
    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;
    
    @Column(name = "processed_by_id")
    private Long processedById; // Staff user ID
    
    @CreationTimestamp
    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;
    
    // Business methods
    public boolean isEmiPayment() {
        return "EMI_PAYMENT".equals(transactionType);
    }
    
    public boolean isDisbursement() {
        return "DISBURSEMENT".equals(transactionType);
    }
    
    public boolean isPenalty() {
        return "PENALTY".equals(transactionType);
    }
    
    public boolean isPrepayment() {
        return "PREPAYMENT".equals(transactionType);
    }
    
    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }
    
    public boolean isPending() {
        return "PENDING".equals(status);
    }
}