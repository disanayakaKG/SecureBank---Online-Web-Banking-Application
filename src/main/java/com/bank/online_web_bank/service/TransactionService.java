package com.bank.online_web_bank.service;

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

/**
 * TransactionService Interface - University Level Banking System
 * Based strictly on existing Transaction entity and repository methods
 */
public interface TransactionService {
    
    // ========== TRANSACTION RETRIEVAL ==========
    
    /**
     * Get transaction by ID
     * @param transactionId Transaction ID
     * @return TransactionResponse or null if not found
     */
    TransactionResponse getTransactionById(Long transactionId);
    
    /**
     * Get transaction entity by ID (for internal service use)
     * @param transactionId Transaction ID
     * @return Transaction entity
     */
    Transaction getTransactionEntityById(Long transactionId);
    
    /**
     * Get transaction by reference number
     * @param transactionReference Transaction reference
     * @return TransactionResponse or null if not found
     */
    TransactionResponse getTransactionByReference(String transactionReference);
    
    /**
     * Get account transactions with pagination
     * @param account Account entity
     * @param pageable Pagination parameters
     * @return Page of TransactionResponse
     */
    Page<TransactionResponse> getAccountTransactions(Account account, Pageable pageable);
    
    /**
     * Get transactions from specific account
     * @param fromAccount Account entity
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransactionsFromAccount(Account fromAccount);
    
    /**
     * Get transactions to specific account
     * @param toAccount Account entity
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransactionsToAccount(Account toAccount);
    
    /**
     * Get user transactions (for customer viewing their transactions)
     * @param userId User ID
     * @param pageable Pagination parameters
     * @return Page of TransactionResponse
     */
    Page<TransactionResponse> getUserTransactions(Long userId, Pageable pageable);
    
    /**
     * Get transactions initiated by user
     * @param user User entity
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransactionsInitiatedBy(User user);
    
    // ========== TRANSACTION BY STATUS ==========
    
    /**
     * Get transactions by status
     * @param status Transaction status
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransactionsByStatus(TransactionStatus status);
    
    /**
     * Get transactions by status with pagination
     * @param status Transaction status
     * @param pageable Pagination parameters
     * @return Page of TransactionResponse
     */
    Page<TransactionResponse> getTransactionsByStatus(TransactionStatus status, Pageable pageable);
    
    /**
     * Get transactions by user and status
     * @param initiatedBy User who initiated
     * @param status Transaction status
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransactionsByUserAndStatus(User initiatedBy, TransactionStatus status);
    
    // ========== TRANSFER OPERATIONS ==========
    
    /**
     * Get account transfers
     * @param account Account entity
     * @return List of transfer TransactionResponse
     */
    List<TransactionResponse> getAccountTransfers(Account account);
    
    /**
     * Get transfers between two accounts
     * @param fromAccount Source account
     * @param toAccount Destination account
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransfersBetweenAccounts(Account fromAccount, Account toAccount);
    
    /**
     * Get external transfers (to beneficiaries)
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getExternalTransfers();
    
    /**
     * Get transfers by beneficiary bank
     * @param bankName Bank name
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransfersByBeneficiaryBank(String bankName);
    
    // ========== TRANSACTION CHANNEL & PROCESSING ==========
    
    /**
     * Get transactions by channel
     * @param transactionChannel Channel name
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransactionsByChannel(String transactionChannel);
    
    /**
     * Get transactions by channel and date range
     * @param channel Channel name
     * @param startDate Start date
     * @param endDate End date
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransactionsByChannelAndDateRange(String channel, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get transactions processed by user
     * @param processedBy User who processed
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransactionsProcessedBy(User processedBy);
    
    // ========== FAILED TRANSACTIONS ==========
    
    /**
     * Get failed transactions with remarks
     * @param status Transaction status
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getFailedTransactionsWithRemarks(TransactionStatus status);
    
    /**
     * Get failed transactions in period
     * @param startDate Start date
     * @param endDate End date
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getFailedTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate);
    
    // ========== REVERSAL OPERATIONS ==========
    
    /**
     * Get reversal transactions
     * @param isReversal Whether to get reversals or originals
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getReversalTransactions(Boolean isReversal);
    
    /**
     * Get transactions for original transaction
     * @param originalTransaction Original transaction entity
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getTransactionsByOriginal(Transaction originalTransaction);
    
    /**
     * Get reversible transactions
     * @param cutoffDate Cutoff date for reversal eligibility
     * @return List of TransactionResponse
     */
    List<TransactionResponse> getReversibleTransactions(LocalDateTime cutoffDate);
    
    // ========== SEARCH OPERATIONS ==========
    
    /**
     * Search transactions by term
     * @param searchTerm Search term
     * @return List of TransactionResponse
     */
    List<TransactionResponse> searchTransactions(String searchTerm);
    
    // ========== TRANSACTION STATISTICS ==========
    
    /**
     * Get total amount by type and period
     * @param transactionType Transaction type
     * @param startDate Start date
     * @param endDate End date
     * @return Total amount
     */
    BigDecimal getTotalAmountByTypeAndPeriod(TransactionType transactionType, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get total debits by account and period
     * @param account Account entity
     * @param startDate Start date
     * @param endDate End date
     * @return Total debit amount
     */
    BigDecimal getTotalDebitsByAccountAndPeriod(Account account, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get total credits by account and period
     * @param account Account entity
     * @param startDate Start date
     * @param endDate End date
     * @return Total credit amount
     */
    BigDecimal getTotalCreditsByAccountAndPeriod(Account account, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get total fees collected
     * @param startDate Start date
     * @param endDate End date
     * @return Total fees amount
     */
    BigDecimal getTotalFeesCollected(LocalDateTime startDate, LocalDateTime endDate);
    
    // ========== VALIDATION METHODS ==========
    
    /**
     * Check if transaction reference is unique
     * @param transactionReference Transaction reference
     * @return true if unique
     */
    boolean isTransactionReferenceUnique(String transactionReference);
    
    /**
     * Validate if user can access transaction
     * @param transactionId Transaction ID
     * @param user User requesting access
     * @return true if user can access
     */
    boolean canUserAccessTransaction(Long transactionId, User user);
    
    // ========== TRANSACTION CREATION ==========
    
    /**
     * Create transfer between accounts
     * @param fromAccount Source account
     * @param toAccount Destination account
     * @param amount Transfer amount
     * @param description Transaction description
     * @param user User initiating transfer
     * @return TransactionResponse
     */
    TransactionResponse createTransfer(Account fromAccount, Account toAccount, BigDecimal amount, String description, User user);
    
    /**
     * Create deposit transaction
     * @param toAccount Destination account
     * @param amount Deposit amount
     * @param description Transaction description
     * @param user User processing deposit
     * @return TransactionResponse
     */
    TransactionResponse createDeposit(Account toAccount, BigDecimal amount, String description, User user);
    
    /**
     * Create withdrawal transaction
     * @param fromAccount Source account
     * @param amount Withdrawal amount
     * @param description Transaction description
     * @param user User processing withdrawal
     * @return TransactionResponse
     */
    TransactionResponse createWithdrawal(Account fromAccount, BigDecimal amount, String description, User user);
    
    /**
     * Create payment transaction
     * @param fromAccount Source account
     * @param amount Payment amount
     * @param description Payment description
     * @param beneficiaryAccount Beneficiary account number
     * @param beneficiaryName Beneficiary name
     * @param beneficiaryBank Beneficiary bank
     * @param user User initiating payment
     * @return TransactionResponse
     */
    TransactionResponse createPayment(Account fromAccount, BigDecimal amount, String description, 
                                    String beneficiaryAccount, String beneficiaryName, String beneficiaryBank, User user);
    
    // ========== TRANSACTION PROCESSING ==========
    
    /**
     * Process pending transaction
     * @param transactionId Transaction ID
     * @param processor User processing transaction
     * @return Updated TransactionResponse
     */
    TransactionResponse processTransaction(Long transactionId, User processor);
    
    /**
     * Approve transaction (for high-value transactions)
     * @param transactionId Transaction ID
     * @param approver User approving transaction
     * @return Updated TransactionResponse
     */
    TransactionResponse approveTransaction(Long transactionId, User approver);
    
    /**
     * Reject transaction
     * @param transactionId Transaction ID
     * @param reason Rejection reason
     * @param rejector User rejecting transaction
     * @return Updated TransactionResponse
     */
    TransactionResponse rejectTransaction(Long transactionId, String reason, User rejector);
    
    /**
     * Complete transaction
     * @param transactionId Transaction ID
     * @param processor User completing transaction
     * @return Updated TransactionResponse
     */
    TransactionResponse completeTransaction(Long transactionId, User processor);
    
    /**
     * Fail transaction
     * @param transactionId Transaction ID
     * @param reason Failure reason
     * @param processor User marking as failed
     * @return Updated TransactionResponse
     */
    TransactionResponse failTransaction(Long transactionId, String reason, User processor);
    
    // ========== TRANSACTION REVERSAL ==========
    
    /**
     * Reverse completed transaction
     * @param originalTransactionId Original transaction ID
     * @param reason Reversal reason
     * @param user User initiating reversal
     * @return Reversal TransactionResponse
     */
    TransactionResponse reverseTransaction(Long originalTransactionId, String reason, User user);
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Generate unique transaction reference
     * @param transactionType Transaction type
     * @return Generated reference
     */
    String generateTransactionReference(TransactionType transactionType);
    
    /**
     * Calculate transaction fees
     * @param amount Transaction amount
     * @param transactionType Transaction type
     * @return Transaction fee
     */
    BigDecimal calculateTransactionFee(BigDecimal amount, TransactionType transactionType);
    
    /**
     * Validate transaction request
     * @param fromAccount Source account (can be null for deposits)
     * @param toAccount Destination account (can be null for withdrawals)
     * @param amount Transaction amount
     * @param user User initiating transaction
     * @return true if valid
     */
    boolean validateTransactionRequest(Account fromAccount, Account toAccount, BigDecimal amount, User user);
}