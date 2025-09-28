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
    
    /**
     * Get transaction by ID
     */
    TransactionResponse getTransactionById(Long transactionId);
    
    /**
     * Get transaction entity by ID
     */
    Transaction getTransactionEntityById(Long transactionId);
    
    /**
     * Get transaction by reference
     */
    TransactionResponse getTransactionByReference(String transactionReference);
    
    /**
     * Get account transactions with pagination
     */
    Page<TransactionResponse> getAccountTransactions(Account account, Pageable pageable);
    
    /**
     * Get transactions from account
     */
    List<TransactionResponse> getTransactionsFromAccount(Account fromAccount);
    
    /**
     * Get transactions to account
     */
    List<TransactionResponse> getTransactionsToAccount(Account toAccount);
    
    /**
     * Get user transactions with pagination
     */
    Page<TransactionResponse> getUserTransactions(Long userId, Pageable pageable);
    
    /**
     * Get transactions initiated by user
     */
    List<TransactionResponse> getTransactionsInitiatedBy(User user);
    
    // ========== TRANSACTION BY STATUS ==========
    
    /**
     * Get transactions by status
     */
    List<TransactionResponse> getTransactionsByStatus(TransactionStatus status);
    
    /**
     * Get transactions by status with pagination
     */
    Page<TransactionResponse> getTransactionsByStatus(TransactionStatus status, Pageable pageable);
    
    /**
     * Get transactions by user and status
     */
    List<TransactionResponse> getTransactionsByUserAndStatus(User initiatedBy, TransactionStatus status);
    
    // ========== TRANSFER OPERATIONS ==========
    
    /**
     * Create transfer from request
     */
    TransactionResponse createTransfer(TransferMoneyRequest request, User currentUser);
    
    /**
     * Get account transfers
     */
    List<TransactionResponse> getAccountTransfers(Account account);
    
    /**
     * Get transfers between accounts
     */
    List<TransactionResponse> getTransfersBetweenAccounts(Account fromAccount, Account toAccount);
    
    /**
     * Get external transfers
     */
    List<TransactionResponse> getExternalTransfers();
    
    /**
     * Get transfers by beneficiary bank
     */
    List<TransactionResponse> getTransfersByBeneficiaryBank(String bankName);
    
    // ========== TRANSACTION CHANNEL & PROCESSING ==========
    
    /**
     * Get transactions by channel
     */
    List<TransactionResponse> getTransactionsByChannel(String transactionChannel);
    
    /**
     * Get transactions by channel and date range
     */
    List<TransactionResponse> getTransactionsByChannelAndDateRange(String channel, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get transactions processed by user
     */
    List<TransactionResponse> getTransactionsProcessedBy(User processedBy);
    
    // ========== FAILED TRANSACTIONS ==========
    
    /**
     * Get failed transactions with remarks
     */
    List<TransactionResponse> getFailedTransactionsWithRemarks(TransactionStatus status);
    
    /**
     * Get failed transactions in period
     */
    List<TransactionResponse> getFailedTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate);
    
    // ========== REVERSAL OPERATIONS ==========
    
    /**
     * Get reversal transactions
     */
    List<TransactionResponse> getReversalTransactions(Boolean isReversal);
    
    /**
     * Get transactions by original transaction
     */
    List<TransactionResponse> getTransactionsByOriginal(Transaction originalTransaction);
    
    /**
     * Get reversible transactions
     */
    List<TransactionResponse> getReversibleTransactions(LocalDateTime cutoffDate);
    
    /**
     * Reverse transaction
     */
    TransactionResponse reverseTransaction(Long originalTransactionId, String reason, User user);
    
    // ========== SEARCH OPERATIONS ==========
    
    /**
     * Search transactions
     */
    List<TransactionResponse> searchTransactions(String searchTerm);
    
    // ========== TRANSACTION STATISTICS ==========
    
    /**
     * Get total amount by type and period
     */
    BigDecimal getTotalAmountByTypeAndPeriod(TransactionType transactionType, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get total debits by account and period
     */
    BigDecimal getTotalDebitsByAccountAndPeriod(Account account, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get total credits by account and period
     */
    BigDecimal getTotalCreditsByAccountAndPeriod(Account account, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get total fees collected
     */
    BigDecimal getTotalFeesCollected(LocalDateTime startDate, LocalDateTime endDate);
    
    // ========== TRANSACTION CREATION ==========
    
    /**
     * Create transfer between accounts
     */
    TransactionResponse createTransfer(Account fromAccount, Account toAccount, BigDecimal amount, String description, User user);
    
    /**
     * Create deposit
     */
    TransactionResponse createDeposit(Account toAccount, BigDecimal amount, String description, User user);
    
    /**
     * Create withdrawal
     */
    TransactionResponse createWithdrawal(Account fromAccount, BigDecimal amount, String description, User user);
    
    /**
     * Create payment
     */
    TransactionResponse createPayment(Account fromAccount, BigDecimal amount, String description, 
                                    String beneficiaryAccount, String beneficiaryName, String beneficiaryBank, User user);
    
    // ========== TRANSACTION PROCESSING ==========
    
    /**
     * Process transaction
     */
    TransactionResponse processTransaction(Long transactionId, User processor);
    
    /**
     * Approve transaction
     */
    TransactionResponse approveTransaction(Long transactionId, User approver);
    
    /**
     * Approve transaction with comments
     */
    TransactionResponse approveTransaction(Long transactionId, User approver, String comments);
    
    /**
     * Reject transaction
     */
    TransactionResponse rejectTransaction(Long transactionId, String reason, User rejector);
    
    /**
     * Reject transaction with detailed reason
     */
    TransactionResponse rejectTransaction(Long transactionId, User rejector, String reason);
    
    /**
     * Complete transaction
     */
    TransactionResponse completeTransaction(Long transactionId, User processor);
    
    /**
     * Fail transaction
     */
    TransactionResponse failTransaction(Long transactionId, String reason, User processor);
    
    // ========== VALIDATION METHODS ==========
    
    /**
     * Check if transaction reference is unique
     */
    boolean isTransactionReferenceUnique(String transactionReference);
    
    /**
     * Check if user can access transaction
     */
    boolean canUserAccessTransaction(Long transactionId, User user);
    
    /**
     * Validate transaction request
     */
    boolean validateTransactionRequest(Account fromAccount, Account toAccount, BigDecimal amount, User user);
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Calculate transaction fee
     */
    BigDecimal calculateTransactionFee(BigDecimal amount, TransactionType transactionType);
    
    /**
     * Generate transaction reference
     */
    String generateTransactionReference(TransactionType transactionType);
    
    // ========== MISSING METHODS FROM IMPLEMENTATION ==========
    
    /**
     * Get transactions by date range
     */
    List<TransactionResponse> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get processed transactions by date range
     */
    List<TransactionResponse> getProcessedTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get transactions by status and date range
     */
    List<TransactionResponse> getTransactionsByStatusAndDateRange(TransactionStatus status, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get high value transactions
     */
    List<TransactionResponse> getHighValueTransactions(BigDecimal threshold, TransactionStatus status);
    
    /**
     * Get pending approval transactions
     */
    List<TransactionResponse> getPendingApprovalTransactions();
    
    /**
     * Get transactions approved by user
     */
    List<TransactionResponse> getTransactionsApprovedBy(User approvedBy);
    
    /**
     * Count transactions in period
     */
    long countTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Count completed transactions in period
     */
    long countCompletedTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get average processing time in seconds
     */
    Double getAverageProcessingTimeSeconds();
    
    /**
     * Get transactions by date
     */
    List<TransactionResponse> getTransactionsByDate(String date);
    
    /**
     * Get transactions by month
     */
    List<TransactionResponse> getTransactionsByMonth(int year, int month);
    
    /**
     * Get recent transactions
     */
    List<TransactionResponse> getRecentTransactions();
    
    /**
     * Get recent transactions by status
     */
    List<TransactionResponse> getRecentTransactionsByStatus(TransactionStatus status);
    
    /**
     * Count transactions by status
     */
    long countTransactionsByStatus(TransactionStatus status);
    
    /**
     * Count transactions by type
     */
    long countTransactionsByType(TransactionType transactionType);
    
    /**
     * Count transactions by channel
     */
    long countTransactionsByChannel(String transactionChannel);
    
    /**
     * Get transactions by IP and date range
     */
    List<TransactionResponse> getTransactionsByIPAndDateRange(String ipAddress, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Count user transactions since date
     */
    long countUserTransactionsSince(User user, LocalDateTime sinceDate);
    
    /**
     * Get account transactions for balance check
     */
    List<TransactionResponse> getAccountTransactionsForBalanceCheck(Account account);
    
    /**
     * Get all transactions
     */
    List<TransactionResponse> getAllTransactions();

    TransactionResponse createLoanPayment(Account fromAccount, Long loanId, BigDecimal amount, User currentUser);

    // ========== NEW METHODS FOR ENHANCED TRANSACTION SYSTEM ==========
    
    /**
     * Transfer money between accounts
     * @param request Transfer details
     * @param user User initiating the transfer
     * @return TransactionResponse with transfer details
     */
    TransactionResponse transferMoney(com.bank.online_web_bank.dto.request.TransferRequest request, User user);
    
    /**
     * Process cash deposit by staff
     * @param accountId Target account ID
     * @param amount Deposit amount
     * @param description Transaction description
     * @param staff Staff member processing the deposit
     * @return TransactionResponse with deposit details
     */
    TransactionResponse processCashDeposit(Long accountId, BigDecimal amount, String description, User staff);
    
    /**
     * Process cash withdrawal by staff
     * @param accountId Source account ID
     * @param amount Withdrawal amount
     * @param description Transaction description
     * @param staff Staff member processing the withdrawal
     * @return TransactionResponse with withdrawal details
     */
    TransactionResponse processCashWithdrawal(Long accountId, BigDecimal amount, String description, User staff);
    
    /**
     * Get user transaction history with pagination
     * @param userId User ID
     * @param accountId Optional account filter
     * @param type Optional transaction type filter
     * @param pageable Pagination information
     * @return Page of TransactionResponse
     */
    Page<TransactionResponse> getUserTransactionHistory(Long userId, Long accountId, String type, Pageable pageable);
    
    /**
     * Get transaction by ID for a specific user
     * @param transactionId Transaction ID
     * @param userId User ID (for security check)
     * @return TransactionResponse
     */
    TransactionResponse getTransactionById(Long transactionId, Long userId);
    
    /**
     * Get all transactions for staff monitoring
     * @param status Optional status filter
     * @param type Optional type filter
     * @param pageable Pagination information
     * @return Page of TransactionResponse
     */
    Page<TransactionResponse> getAllTransactionsForStaff(String status, String type, Pageable pageable);
    
    /**
     * Cancel/Reverse a transaction
     * @param transactionId Transaction ID
     * @param userId User ID (for security check)
     * @param reason Cancellation reason
     * @return TransactionResponse with cancellation details
     */
    TransactionResponse cancelTransaction(Long transactionId, Long userId, String reason);
    
    /**
     * Get transaction statistics for user
     * @param userId User ID
     * @param period Period filter (daily, weekly, monthly)
     * @return Map with statistics
     */
    java.util.Map<String, Object> getTransactionStatistics(Long userId, String period);

}