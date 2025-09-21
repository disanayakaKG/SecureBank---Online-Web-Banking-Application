package com.bank.online_web_bank.mapper;

import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.dto.response.TransactionResponse;
import com.bank.online_web_bank.entity.LoanTransaction;
import com.bank.online_web_bank.enums.TransactionStatus;
import com.bank.online_web_bank.enums.TransactionType;

import java.math.BigDecimal;

/**
 * TransactionMapper - Simple and comprehensive mapper for Transaction entities
 * University Level Implementation for Sri Lankan banking system
 */
public class TransactionMapper {
    
    // Transaction entity → TransactionResponse
    public static TransactionResponse toResponse(Transaction transaction) {
        if (transaction == null) {
            return null;
        }
        
        return TransactionResponse.builder()
                .transactionId(transaction.getTransactionId())
                .transactionReference(transaction.getTransactionReference())
                .transactionType(transaction.getTransactionType())
                .status(transaction.getStatus())
                
                // Account information
                .fromAccountId(transaction.getFromAccount() != null ? transaction.getFromAccount().getAccountId() : null)
                .fromAccountNumber(transaction.getFromAccount() != null ? transaction.getFromAccount().getAccountNumber() : null)
                .toAccountId(transaction.getToAccount() != null ? transaction.getToAccount().getAccountId() : null)
                .toAccountNumber(transaction.getToAccount() != null ? transaction.getToAccount().getAccountNumber() : null)
                
                // Financial details
                .amount(transaction.getAmount())
                .transactionFee(transaction.getTransactionFee())
                .serviceCharge(transaction.getServiceCharge())
                .totalAmount(transaction.getTotalAmount())
                
                // Transaction details
                .description(transaction.getDescription())
                .remarks(transaction.getRemarks())
                
                // Balance information
                .fromAccountBalance(transaction.getFromAccountBalance())
                .toAccountBalance(transaction.getToAccountBalance())
                
                // External transfer details
                .beneficiaryAccount(transaction.getBeneficiaryAccount())
                .beneficiaryName(transaction.getBeneficiaryName())
                .beneficiaryBank(transaction.getBeneficiaryBank())
                .externalReference(transaction.getExternalReference())
                
                // Processing information
                .initiatedById(transaction.getInitiatedBy() != null ? transaction.getInitiatedBy().getUserId() : null)
                .initiatedByName(transaction.getInitiatedBy() != null ? transaction.getInitiatedBy().getFullName() : null)
                .processedById(transaction.getProcessedBy() != null ? transaction.getProcessedBy().getUserId() : null)
                .processedByName(transaction.getProcessedBy() != null ? transaction.getProcessedBy().getFullName() : null)
                .approvedById(transaction.getApprovedBy() != null ? transaction.getApprovedBy().getUserId() : null)
                .approvedByName(transaction.getApprovedBy() != null ? transaction.getApprovedBy().getFullName() : null)
                
                // Timestamps
                .createdAt(transaction.getCreatedAt())
                .processedAt(transaction.getProcessedAt())
                .updatedAt(transaction.getUpdatedAt())
                
                // Channel and security information
                .transactionChannel(transaction.getTransactionChannel())
                .deviceInfo(transaction.getDeviceInfo())
                .ipAddress(transaction.getIpAddress())
                .locationInfo(transaction.getLocationInfo())
                
                // Reversal information
                .isReversal(transaction.getIsReversal())
                .originalTransactionId(transaction.getOriginalTransaction() != null ? transaction.getOriginalTransaction().getTransactionId() : null)
                .originalTransactionReference(transaction.getOriginalTransaction() != null ? transaction.getOriginalTransaction().getTransactionReference() : null)
                .reversalReason(transaction.getReversalReason())
                
                .build();
    }
    
    // LoanTransaction entity → TransactionResponse
    public static TransactionResponse toLoanTransactionResponse(LoanTransaction loanTransaction) {
        if (loanTransaction == null) {
            return null;
        }
        
        // Convert loan transaction type to standard transaction type
        TransactionType transactionType = mapLoanTransactionType(loanTransaction.getTransactionType());
        TransactionStatus status = mapLoanTransactionStatus(loanTransaction.getStatus());
        
        return TransactionResponse.builder()
                .transactionId(loanTransaction.getTransactionId())
                .transactionReference(loanTransaction.getReferenceNumber())
                .transactionType(transactionType)
                .status(status)
                
                // Account information (loan transactions may have different structure)
                .fromAccountId(loanTransaction.getFromAccountId())
                .toAccountId(loanTransaction.getToAccountId())
                
                // Financial details
                .amount(loanTransaction.getAmount())
                .transactionFee(BigDecimal.ZERO) // Loan transactions typically don't have separate fees
                .serviceCharge(BigDecimal.ZERO)
                .totalAmount(loanTransaction.getAmount())
                
                // Transaction details
                .description(getLoanTransactionDescription(loanTransaction))
                .remarks(loanTransaction.getRemarks())
                
                // Balance information
                .toAccountBalance(loanTransaction.getOutstandingBalance()) // For loan context, this is remaining balance
                
                // Processing information
                .processedById(loanTransaction.getProcessedById())
                
                // Timestamps
                .createdAt(loanTransaction.getTransactionDate())
                .processedAt(loanTransaction.getTransactionDate()) // Loan transactions are typically processed immediately
                .updatedAt(loanTransaction.getTransactionDate())
                
                // Channel information
                .transactionChannel(loanTransaction.getPaymentMethod())
                
                // Mark as loan-related
                .isReversal(false)
                
                .build();
    }
    
    // Helper method to map loan transaction types to standard transaction types
    private static TransactionType mapLoanTransactionType(String loanTransactionType) {
        if (loanTransactionType == null) {
            return TransactionType.PAYMENT;
        }
        
        switch (loanTransactionType.toUpperCase()) {
            case "EMI_PAYMENT":
                return TransactionType.LOAN_EMI;
            case "DISBURSEMENT":
                return TransactionType.LOAN_DISBURSEMENT;
            case "PENALTY":
                return TransactionType.FEE;
            case "PREPAYMENT":
                return TransactionType.LOAN_PAYMENT;
            default:
                return TransactionType.PAYMENT;
        }
    }
    
    // Helper method to map loan transaction status to standard transaction status
    private static TransactionStatus mapLoanTransactionStatus(String loanStatus) {
        if (loanStatus == null) {
            return TransactionStatus.PENDING;
        }
        
        switch (loanStatus.toUpperCase()) {
            case "COMPLETED":
                return TransactionStatus.COMPLETED;
            case "PENDING":
                return TransactionStatus.PENDING;
            case "FAILED":
                return TransactionStatus.FAILED;
            case "REVERSED":
                return TransactionStatus.CANCELLED;
            default:
                return TransactionStatus.COMPLETED;
        }
    }
    
    // Helper method to create meaningful descriptions for loan transactions
    private static String getLoanTransactionDescription(LoanTransaction loanTransaction) {
        if (loanTransaction.getTransactionType() == null) {
            return "Loan Transaction";
        }
        
        switch (loanTransaction.getTransactionType().toUpperCase()) {
            case "EMI_PAYMENT":
                if (loanTransaction.getEmiNumber() != null) {
                    return "EMI Payment #" + loanTransaction.getEmiNumber();
                }
                return "EMI Payment";
            case "DISBURSEMENT":
                return "Loan Disbursement";
            case "PENALTY":
                return "Penalty Charge";
            case "PREPAYMENT":
                return "Loan Prepayment";
            default:
                return "Loan Transaction - " + loanTransaction.getTransactionType();
        }
    }
    
    // Helper method to create summary response (for listing views)
    public static TransactionResponse toSummaryResponse(Transaction transaction) {
        if (transaction == null) {
            return null;
        }
        
        return TransactionResponse.builder()
                .transactionId(transaction.getTransactionId())
                .transactionReference(transaction.getTransactionReference())
                .transactionType(transaction.getTransactionType())
                .status(transaction.getStatus())
                .amount(transaction.getAmount())
                .totalAmount(transaction.getTotalAmount())
                .description(transaction.getDescription())
                .fromAccountNumber(transaction.getFromAccount() != null ? transaction.getFromAccount().getAccountNumber() : null)
                .toAccountNumber(transaction.getToAccount() != null ? transaction.getToAccount().getAccountNumber() : null)
                .beneficiaryName(transaction.getBeneficiaryName())
                .beneficiaryBank(transaction.getBeneficiaryBank())
                .createdAt(transaction.getCreatedAt())
                .processedAt(transaction.getProcessedAt())
                .transactionChannel(transaction.getTransactionChannel())
                .isReversal(transaction.getIsReversal())
                .build();
    }
    
    // Helper method to create summary response for loan transactions
    public static TransactionResponse toLoanTransactionSummaryResponse(LoanTransaction loanTransaction) {
        if (loanTransaction == null) {
            return null;
        }
        
        TransactionType transactionType = mapLoanTransactionType(loanTransaction.getTransactionType());
        TransactionStatus status = mapLoanTransactionStatus(loanTransaction.getStatus());
        
        return TransactionResponse.builder()
                .transactionId(loanTransaction.getTransactionId())
                .transactionReference(loanTransaction.getReferenceNumber())
                .transactionType(transactionType)
                .status(status)
                .amount(loanTransaction.getAmount())
                .totalAmount(loanTransaction.getAmount())
                .description(getLoanTransactionDescription(loanTransaction))
                .createdAt(loanTransaction.getTransactionDate())
                .processedAt(loanTransaction.getTransactionDate())
                .transactionChannel(loanTransaction.getPaymentMethod())
                .isReversal(false)
                .build();
    }
    
    // Validation helper for transaction mapping
    public static boolean isValidTransaction(Transaction transaction) {
        if (transaction == null) {
            return false;
        }
        
        // Basic validation
        return transaction.getTransactionReference() != null && 
               transaction.getAmount() != null && 
               transaction.getTransactionType() != null &&
               transaction.getStatus() != null;
    }
    
    // Validation helper for loan transaction mapping
    public static boolean isValidLoanTransaction(LoanTransaction loanTransaction) {
        if (loanTransaction == null) {
            return false;
        }
        
        // Basic validation
        return loanTransaction.getReferenceNumber() != null && 
               loanTransaction.getAmount() != null && 
               loanTransaction.getTransactionType() != null;
    }
    
    // Helper method to determine if transaction is customer-facing
    public static boolean isCustomerTransaction(Transaction transaction) {
        if (transaction == null) {
            return false;
        }
        
        return transaction.getTransactionType().isCustomerInitiated() ||
               transaction.getTransactionType().isCredit();
    }
    
    // Helper method to format transaction for customer display
    public static TransactionResponse toCustomerResponse(Transaction transaction) {
        TransactionResponse response = toResponse(transaction);
        
        if (response != null) {
            // Remove sensitive staff information for customer view
            response.setProcessedById(null);
            response.setProcessedByName(null);
            response.setApprovedById(null);
            response.setApprovedByName(null);
            response.setIpAddress(null);
            response.setDeviceInfo(null);
        }
        
        return response;
    }
    
    // Helper method to format loan transaction for customer display
    public static TransactionResponse toLoanCustomerResponse(LoanTransaction loanTransaction) {
        TransactionResponse response = toLoanTransactionResponse(loanTransaction);
        
        if (response != null) {
            // Remove sensitive information for customer view
            response.setProcessedById(null);
            response.setProcessedByName(null);
            response.setIpAddress(null);
            response.setDeviceInfo(null);
        }
        
        return response;
    }
}
