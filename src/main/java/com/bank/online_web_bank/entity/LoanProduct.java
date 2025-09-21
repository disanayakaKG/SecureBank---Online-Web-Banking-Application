package com.bank.online_web_bank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.bank.online_web_bank.enums.LoanType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * LoanProduct Entity - University Level Banking System
 * Defines loan product templates with rates and limits
 */
@Entity
@Table(name = "loan_products", 
       indexes = {
           @Index(name = "idx_product_code", columnList = "productCode"),
           @Index(name = "idx_loan_type", columnList = "loanType"),
           @Index(name = "idx_is_active", columnList = "isActive")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanProduct {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;
    
    @Column(name = "product_code", unique = true, nullable = false, length = 20)
    private String productCode; // HL001, PL001, CL001
    
    @Column(name = "product_name", nullable = false, length = 100)
    private String productName; // Home Loan Premium, Personal Loan Standard
    
    @Enumerated(EnumType.STRING)
    @Column(name = "loan_type", nullable = false)
    private LoanType loanType;
    
    @Column(name = "current_interest_rate", precision = 5, scale = 2, nullable = false)
    private BigDecimal currentInterestRate; // Gets updated from SystemConfig
    
    @Column(name = "min_interest_rate", precision = 5, scale = 2)
    private BigDecimal minInterestRate;
    
    @Column(name = "max_interest_rate", precision = 5, scale = 2)
    private BigDecimal maxInterestRate;
    
    @Column(name = "min_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal minAmount;
    
    @Column(name = "max_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal maxAmount;
    
    @Column(name = "min_tenure_months", nullable = false)
    private Integer minTenureMonths;
    
    @Column(name = "max_tenure_months", nullable = false)
    private Integer maxTenureMonths;
    
    @Column(name = "processing_fee", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal processingFee = BigDecimal.ZERO;
    
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Business methods
    public boolean isSecuredLoan() {
        return loanType == LoanType.HOME_LOAN || loanType == LoanType.CAR_LOAN || loanType == LoanType.GOLD_LOAN;
    }
    
    public boolean isValidAmount(BigDecimal amount) {
        return amount.compareTo(minAmount) >= 0 && amount.compareTo(maxAmount) <= 0;
    }
    
    public boolean isValidTenure(Integer months) {
        return months >= minTenureMonths && months <= maxTenureMonths;
    }
}