package com.bank.online_web_bank.service;

import com.bank.online_web_bank.dto.request.TransferMoneyRequest;
import com.bank.online_web_bank.dto.response.TransactionResponse;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.TransactionStatus;
import com.bank.online_web_bank.enums.TransactionType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionService {
    
    // ========== TRANSACTION RETRIEVAL ==========

    TransactionResponse getTransactionById(Long transactionId);

    Transaction getTransactionEntityById(Long transactionId);
    
    TransactionResponse getTransactionByReference(String transactionReference);

    Page<TransactionResponse> getAccountTransactions(Account account, Pageable pageable);

    List<TransactionResponse> getTransactionsFromAccount(Account fromAccount);

    List<TransactionResponse> getTransactionsToAccount(Account toAccount);

    Page<TransactionResponse> getUserTransactions(Long userId, Pageable pageable);

    List<TransactionResponse> getTransactionsInitiatedBy(User user);
    
    // ========== TRANSACTION BY STATUS ==========

    List<TransactionResponse> getTransactionsByStatus(TransactionStatus status);

    Page<TransactionResponse> getTransactionsByStatus(TransactionStatus status, Pageable pageable);

    List<TransactionResponse> getTransactionsByUserAndStatus(User initiatedBy, TransactionStatus status);
    
    // ========== TRANSFER OPERATIONS ==========

    TransactionResponse createTransfer(TransferMoneyRequest request, User currentUser);

    List<TransactionResponse> getAccountTransfers(Account account);

    List<TransactionResponse> getTransfersBetweenAccounts(Account fromAccount, Account toAccount);

    List<TransactionResponse> getExternalTransfers();

    List<TransactionResponse> getTransfersByBeneficiaryBank(String bankName);
    
    // ========== TRANSACTION CHANNEL & PROCESSING ==========

    List<TransactionResponse> getTransactionsByChannel(String transactionChannel);

    List<TransactionResponse> getTransactionsByChannelAndDateRange(String channel, LocalDateTime startDate, LocalDateTime endDate);

    List<TransactionResponse> getTransactionsProcessedBy(User processedBy);
    
    // ========== FAILED TRANSACTIONS ==========

    List<TransactionResponse> getFailedTransactionsWithRemarks(TransactionStatus status);

    List<TransactionResponse> getFailedTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate);
    
    // ========== REVERSAL OPERATIONS ==========

    List<TransactionResponse> getReversalTransactions(Boolean isReversal);

    List<TransactionResponse> getTransactionsByOriginal(Transaction originalTransaction);

    List<TransactionResponse> getReversibleTransactions(LocalDateTime cutoffDate);

    TransactionResponse reverseTransaction(Long originalTransactionId, String reason, User user);
    
    // ========== SEARCH OPERATIONS ==========

    List<TransactionResponse> searchTransactions(String searchTerm);
    
    // ========== TRANSACTION STATISTICS ==========

    BigDecimal getTotalAmountByTypeAndPeriod(TransactionType transactionType, LocalDateTime startDate, LocalDateTime endDate);

    BigDecimal getTotalDebitsByAccountAndPeriod(Account account, LocalDateTime startDate, LocalDateTime endDate);

    BigDecimal getTotalCreditsByAccountAndPeriod(Account account, LocalDateTime startDate, LocalDateTime endDate);

    BigDecimal getTotalFeesCollected(LocalDateTime startDate, LocalDateTime endDate);
    
    // ========== TRANSACTION CREATION ==========

    TransactionResponse createTransfer(Account fromAccount, Account toAccount, BigDecimal amount, String description, User user);

    TransactionResponse createDeposit(Account toAccount, BigDecimal amount, String description, User user);

    TransactionResponse createWithdrawal(Account fromAccount, BigDecimal amount, String description, User user);

    TransactionResponse createPayment(Account fromAccount, BigDecimal amount, String description, 
                                    String beneficiaryAccount, String beneficiaryName, String beneficiaryBank, User user);
    
    // ========== TRANSACTION PROCESSING ==========

    TransactionResponse processTransaction(Long transactionId, User processor);
    
    TransactionResponse approveTransaction(Long transactionId, User approver);

    TransactionResponse approveTransaction(Long transactionId, User approver, String comments);

    TransactionResponse rejectTransaction(Long transactionId, String reason, User rejector);

    TransactionResponse rejectTransaction(Long transactionId, User rejector, String reason);

    TransactionResponse completeTransaction(Long transactionId, User processor);

    TransactionResponse failTransaction(Long transactionId, String reason, User processor);
    
    // ========== VALIDATION METHODS ==========
    
    boolean isTransactionReferenceUnique(String transactionReference);

    boolean canUserAccessTransaction(Long transactionId, User user);

    boolean validateTransactionRequest(Account fromAccount, Account toAccount, BigDecimal amount, User user);
    
    // ========== UTILITY METHODS ==========

    BigDecimal calculateTransactionFee(BigDecimal amount, TransactionType transactionType);

    String generateTransactionReference(TransactionType transactionType);
    
    // ========== MISSING METHODS FROM IMPLEMENTATION ==========

    List<TransactionResponse> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    List<TransactionResponse> getProcessedTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    List<TransactionResponse> getTransactionsByStatusAndDateRange(TransactionStatus status, LocalDateTime startDate, LocalDateTime endDate);

    List<TransactionResponse> getHighValueTransactions(BigDecimal threshold, TransactionStatus status);

    List<TransactionResponse> getPendingApprovalTransactions();

    List<TransactionResponse> getTransactionsApprovedBy(User approvedBy);

    long countTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate);
    
    long countCompletedTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate);

    Double getAverageProcessingTimeSeconds();

    List<TransactionResponse> getTransactionsByDate(String date);

    List<TransactionResponse> getTransactionsByMonth(int year, int month);

    List<TransactionResponse> getRecentTransactions();

    List<TransactionResponse> getRecentTransactionsByStatus(TransactionStatus status);

    long countTransactionsByStatus(TransactionStatus status);

    long countTransactionsByType(TransactionType transactionType);

    long countTransactionsByChannel(String transactionChannel);

    List<TransactionResponse> getTransactionsByIPAndDateRange(String ipAddress, LocalDateTime startDate, LocalDateTime endDate);

    long countUserTransactionsSince(User user, LocalDateTime sinceDate);

    List<TransactionResponse> getAccountTransactionsForBalanceCheck(Account account);

    List<TransactionResponse> getAllTransactions();

    TransactionResponse createLoanPayment(Account fromAccount, Long loanId, BigDecimal amount, User currentUser);

    // ========== ENHANCED TRANSACTION SYSTEM ==========
    
    TransactionResponse transferMoney(com.bank.online_web_bank.dto.request.TransferRequest request, User user);
    
    TransactionResponse processCashDeposit(Long accountId, BigDecimal amount, String description, User staff);

    TransactionResponse processCashWithdrawal(Long accountId, BigDecimal amount, String description, User staff);

    Page<TransactionResponse> getUserTransactionHistory(Long userId, Long accountId, String type, Pageable pageable);

    TransactionResponse getTransactionById(Long transactionId, Long userId);

    Page<TransactionResponse> getAllTransactionsForStaff(String status, String type, Pageable pageable);
    
    TransactionResponse cancelTransaction(Long transactionId, Long userId, String reason);
    
    java.util.Map<String, Object> getTransactionStatistics(Long userId, String period);

}