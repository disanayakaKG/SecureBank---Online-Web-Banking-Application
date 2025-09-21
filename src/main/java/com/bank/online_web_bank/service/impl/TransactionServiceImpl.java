package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.response.TransactionResponse;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.TransactionStatus;
import com.bank.online_web_bank.enums.TransactionType;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.exception.custom.InvalidTransactionException;
import com.bank.online_web_bank.mapper.TransactionMapper;
import com.bank.online_web_bank.repository.TransactionRepository;
import com.bank.online_web_bank.service.TransactionService;
import com.bank.online_web_bank.service.AccountService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * TransactionServiceImpl - University Level Implementation
 * Based strictly on existing Transaction entity and repository methods
 */
@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private AccountService accountService;
    
    // Transaction fee configuration
    private static final BigDecimal TRANSFER_FEE_RATE = new BigDecimal("0.001"); // 0.1%
    private static final BigDecimal PAYMENT_FEE_RATE = new BigDecimal("0.002"); // 0.2%
    private static final BigDecimal MIN_TRANSFER_FEE = new BigDecimal("5.00");
    private static final BigDecimal MAX_TRANSFER_FEE = new BigDecimal("100.00");
    private static final BigDecimal CASH_TRANSACTION_FEE = new BigDecimal("10.00");
    
    // ========== TRANSACTION RETRIEVAL ==========
    
    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(Long transactionId) {
        Transaction transaction = getTransactionEntityById(transactionId);
        return TransactionMapper.toResponse(transaction);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Transaction getTransactionEntityById(Long transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new InvalidTransactionException("Transaction not found with ID: " + transactionId));
    }
    
    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionByReference(String transactionReference) {
        Transaction transaction = transactionRepository.findByTransactionReference(transactionReference)
                .orElse(null);
        return transaction != null ? TransactionMapper.toResponse(transaction) : null;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAccountTransactions(Account account, Pageable pageable) {
        Page<Transaction> transactions = transactionRepository.findAccountTransactions(account, pageable);
        return transactions.map(TransactionMapper::toResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsFromAccount(Account fromAccount) {
        List<Transaction> transactions = transactionRepository.findByFromAccountOrderByCreatedAtDesc(fromAccount);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsToAccount(Account toAccount) {
        List<Transaction> transactions = transactionRepository.findByToAccountOrderByCreatedAtDesc(toAccount);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getUserTransactions(Long userId, Pageable pageable) {
        Page<Transaction> transactions = transactionRepository.findUserTransactions(userId, pageable);
        return transactions.map(TransactionMapper::toResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsInitiatedBy(User user) {
        List<Transaction> transactions = transactionRepository.findTransactionsInitiatedBy(user);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== TRANSACTION BY STATUS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByStatus(TransactionStatus status) {
        List<Transaction> transactions = transactionRepository.findByStatusOrderByCreatedAtAsc(status);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionsByStatus(TransactionStatus status, Pageable pageable) {
        Page<Transaction> transactions = transactionRepository.findByStatusOrderByCreatedAtAsc(status, pageable);
        return transactions.map(TransactionMapper::toResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByUserAndStatus(User initiatedBy, TransactionStatus status) {
        List<Transaction> transactions = transactionRepository.findByInitiatedByAndStatusOrderByCreatedAtDesc(initiatedBy, status);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== TRANSFER OPERATIONS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAccountTransfers(Account account) {
        List<Transaction> transactions = transactionRepository.findAccountTransfers(account);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransfersBetweenAccounts(Account fromAccount, Account toAccount) {
        List<Transaction> transactions = transactionRepository.findTransfersBetweenAccounts(fromAccount, toAccount);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getExternalTransfers() {
        List<Transaction> transactions = transactionRepository.findByBeneficiaryAccountIsNotNullOrderByCreatedAtDesc();
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransfersByBeneficiaryBank(String bankName) {
        List<Transaction> transactions = transactionRepository.findByBeneficiaryBankContainingIgnoreCaseOrderByCreatedAtDesc(bankName);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== TRANSACTION CHANNEL & PROCESSING ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByChannel(String transactionChannel) {
        List<Transaction> transactions = transactionRepository.findByTransactionChannelOrderByCreatedAtDesc(transactionChannel);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByChannelAndDateRange(String channel, LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = transactionRepository.findTransactionsByChannelAndDateRange(channel, startDate, endDate);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsProcessedBy(User processedBy) {
        List<Transaction> transactions = transactionRepository.findByProcessedByOrderByProcessedAtDesc(processedBy);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== FAILED TRANSACTIONS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getFailedTransactionsWithRemarks(TransactionStatus status) {
        List<Transaction> transactions = transactionRepository.findByStatusAndRemarksIsNotNullOrderByCreatedAtDesc(status);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getFailedTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = transactionRepository.findFailedTransactionsInPeriod(startDate, endDate);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== REVERSAL OPERATIONS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getReversalTransactions(Boolean isReversal) {
        List<Transaction> transactions = transactionRepository.findByIsReversalOrderByCreatedAtDesc(isReversal);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByOriginal(Transaction originalTransaction) {
        List<Transaction> transactions = transactionRepository.findByOriginalTransactionOrderByCreatedAtDesc(originalTransaction);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getReversibleTransactions(LocalDateTime cutoffDate) {
        List<Transaction> transactions = transactionRepository.findReversibleTransactions(cutoffDate);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== SEARCH OPERATIONS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> searchTransactions(String searchTerm) {
        List<Transaction> transactions = transactionRepository.findBySearchTerm(searchTerm);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== TRANSACTION STATISTICS ==========
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalAmountByTypeAndPeriod(TransactionType transactionType, LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal total = transactionRepository.getTotalAmountByTypeAndPeriod(transactionType, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalDebitsByAccountAndPeriod(Account account, LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal total = transactionRepository.getTotalDebitsByAccountAndPeriod(account, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalCreditsByAccountAndPeriod(Account account, LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal total = transactionRepository.getTotalCreditsByAccountAndPeriod(account, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalFeesCollected(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal total = transactionRepository.getTotalFeesCollected(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    // ========== VALIDATION METHODS ==========
    
    @Override
    @Transactional(readOnly = true)
    public boolean isTransactionReferenceUnique(String transactionReference) {
        return !transactionRepository.existsByTransactionReference(transactionReference);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canUserAccessTransaction(Long transactionId, User user) {
        Transaction transaction = getTransactionEntityById(transactionId);
        
        // Customer can only access their own transactions
        if (user.getRole() == UserRole.CUSTOMER) {
            return isUserOwnTransaction(transaction, user);
        }
        
        // Staff can access all transactions
        return user.getRole() == UserRole.CASHIER || 
               user.getRole() == UserRole.BANK_MANAGER ||
               user.getRole() == UserRole.IT_PERSONNEL ||
               user.getRole() == UserRole.LOAN_MANAGER ||
               user.getRole() == UserRole.CUSTOMER_SUPPORT;
    }
    
    // ========== TRANSACTION CREATION ==========
    
    @Override
    public TransactionResponse createTransfer(Account fromAccount, Account toAccount, BigDecimal amount, String description, User user) {
        // Validate transaction request
        if (!validateTransactionRequest(fromAccount, toAccount, amount, user)) {
            throw new InvalidTransactionException("Invalid transfer request");
        }
        
        // Calculate fees
        BigDecimal transactionFee = calculateTransactionFee(amount, TransactionType.TRANSFER);
        BigDecimal totalAmount = amount.add(transactionFee);
        
        // Check sufficient balance including fees
        if (!accountService.hasSufficientBalance(fromAccount.getAccountId(), totalAmount)) {
            throw new InvalidTransactionException("Insufficient balance for transfer including fees");
        }
        
        // Generate transaction reference
        String transactionReference = generateTransactionReference(TransactionType.TRANSFER);
        
        // Create transaction entity
        Transaction transaction = Transaction.builder()
                .transactionReference(transactionReference)
                .transactionType(TransactionType.TRANSFER)
                .status(TransactionStatus.PENDING)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .amount(amount)
                .transactionFee(transactionFee)
                .serviceCharge(BigDecimal.ZERO)
                .totalAmount(totalAmount)
                .description(description)
                .fromAccountBalance(fromAccount.getBalance())
                .toAccountBalance(toAccount.getBalance())
                .initiatedBy(user)
                .transactionChannel("WEB")
                .isReversal(false)
                .build();
        
        // Save transaction
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Process the transaction immediately for internal transfers
        if (isInternalTransfer(fromAccount, toAccount)) {
            return processInternalTransfer(savedTransaction, user);
        }
        
        return TransactionMapper.toResponse(savedTransaction);
    }
    
    @Override
    public TransactionResponse createDeposit(Account toAccount, BigDecimal amount, String description, User user) {
        // Validate deposit request
        if (!validateTransactionRequest(null, toAccount, amount, user)) {
            throw new InvalidTransactionException("Invalid deposit request");
        }
        
        // Calculate fees (usually no fee for deposits)
        BigDecimal transactionFee = calculateTransactionFee(amount, TransactionType.DEPOSIT);
        BigDecimal totalAmount = amount;
        
        // Generate transaction reference
        String transactionReference = generateTransactionReference(TransactionType.DEPOSIT);
        
        // Create transaction entity
        Transaction transaction = Transaction.builder()
                .transactionReference(transactionReference)
                .transactionType(TransactionType.DEPOSIT)
                .status(TransactionStatus.PENDING)
                .toAccount(toAccount)
                .amount(amount)
                .transactionFee(transactionFee)
                .serviceCharge(CASH_TRANSACTION_FEE)
                .totalAmount(totalAmount)
                .description(description)
                .toAccountBalance(toAccount.getBalance())
                .initiatedBy(user)
                .processedBy(user)
                .transactionChannel("BRANCH")
                .isReversal(false)
                .build();
        
        // Save and immediately process deposit
        Transaction savedTransaction = transactionRepository.save(transaction);
        return processTransaction(savedTransaction.getTransactionId(), user);
    }
    
    @Override
    public TransactionResponse createWithdrawal(Account fromAccount, BigDecimal amount, String description, User user) {
        // Validate withdrawal request
        if (!validateTransactionRequest(fromAccount, null, amount, user)) {
            throw new InvalidTransactionException("Invalid withdrawal request");
        }
        
        // Calculate fees
        BigDecimal transactionFee = calculateTransactionFee(amount, TransactionType.WITHDRAWAL);
        BigDecimal totalAmount = amount.add(transactionFee);
        
        // Check sufficient balance including fees
        if (!accountService.hasSufficientBalance(fromAccount.getAccountId(), totalAmount)) {
            throw new InvalidTransactionException("Insufficient balance for withdrawal including fees");
        }
        
        // Generate transaction reference
        String transactionReference = generateTransactionReference(TransactionType.WITHDRAWAL);
        
        // Create transaction entity
        Transaction transaction = Transaction.builder()
                .transactionReference(transactionReference)
                .transactionType(TransactionType.WITHDRAWAL)
                .status(TransactionStatus.PENDING)
                .fromAccount(fromAccount)
                .amount(amount)
                .transactionFee(transactionFee)
                .serviceCharge(CASH_TRANSACTION_FEE)
                .totalAmount(totalAmount)
                .description(description)
                .fromAccountBalance(fromAccount.getBalance())
                .initiatedBy(user)
                .processedBy(user)
                .transactionChannel("BRANCH")
                .isReversal(false)
                .build();
        
        // Save and immediately process withdrawal
        Transaction savedTransaction = transactionRepository.save(transaction);
        return processTransaction(savedTransaction.getTransactionId(), user);
    }
    
    @Override
    public TransactionResponse createPayment(Account fromAccount, BigDecimal amount, String description, 
                                           String beneficiaryAccount, String beneficiaryName, String beneficiaryBank, User user) {
        // Validate payment request
        if (!validateTransactionRequest(fromAccount, null, amount, user)) {
            throw new InvalidTransactionException("Invalid payment request");
        }
        
        // Calculate fees
        BigDecimal transactionFee = calculateTransactionFee(amount, TransactionType.PAYMENT);
        BigDecimal totalAmount = amount.add(transactionFee);
        
        // Check sufficient balance including fees
        if (!accountService.hasSufficientBalance(fromAccount.getAccountId(), totalAmount)) {
            throw new InvalidTransactionException("Insufficient balance for payment including fees");
        }
        
        // Generate transaction reference
        String transactionReference = generateTransactionReference(TransactionType.PAYMENT);
        
        // Create transaction entity
        Transaction transaction = Transaction.builder()
                .transactionReference(transactionReference)
                .transactionType(TransactionType.PAYMENT)
                .status(TransactionStatus.PENDING)
                .fromAccount(fromAccount)
                .amount(amount)
                .transactionFee(transactionFee)
                .serviceCharge(BigDecimal.ZERO)
                .totalAmount(totalAmount)
                .description(description)
                .fromAccountBalance(fromAccount.getBalance())
                .beneficiaryAccount(beneficiaryAccount)
                .beneficiaryName(beneficiaryName)
                .beneficiaryBank(beneficiaryBank)
                .initiatedBy(user)
                .transactionChannel("WEB")
                .isReversal(false)
                .build();
        
        // Save transaction (external payments need manual processing)
        Transaction savedTransaction = transactionRepository.save(transaction);
        return TransactionMapper.toResponse(savedTransaction);
    }
    
    // ========== TRANSACTION PROCESSING ==========
    
    @Override
    public TransactionResponse processTransaction(Long transactionId, User processor) {
        Transaction transaction = getTransactionEntityById(transactionId);
        
        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new InvalidTransactionException("Only pending transactions can be processed");
        }
        
        try {
            // Update account balances
            if (transaction.getFromAccount() != null) {
                accountService.debitAccount(
                    transaction.getFromAccount().getAccountId(), 
                    transaction.getTotalAmount(), 
                    "Transaction: " + transaction.getTransactionReference(), 
                    processor
                );
            }
            
            if (transaction.getToAccount() != null) {
                accountService.creditAccount(
                    transaction.getToAccount().getAccountId(), 
                    transaction.getAmount(), 
                    "Transaction: " + transaction.getTransactionReference(), 
                    processor
                );
            }
            
            // Update transaction status
            transaction.setStatus(TransactionStatus.COMPLETED);
            transaction.setProcessedBy(processor);
            transaction.setProcessedAt(LocalDateTime.now());
            
            Transaction updatedTransaction = transactionRepository.save(transaction);
            return TransactionMapper.toResponse(updatedTransaction);
            
        } catch (Exception e) {
            return failTransaction(transactionId, "Processing failed: " + e.getMessage(), processor);
        }
    }
    
    @Override
    public TransactionResponse approveTransaction(Long transactionId, User approver) {
        Transaction transaction = getTransactionEntityById(transactionId);
        
        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new InvalidTransactionException("Only pending transactions can be approved");
        }
        
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setApprovedBy(approver);
        
        Transaction updatedTransaction = transactionRepository.save(transaction);
        return TransactionMapper.toResponse(updatedTransaction);
    }
    
    @Override
    public TransactionResponse rejectTransaction(Long transactionId, String reason, User rejector) {
        Transaction transaction = getTransactionEntityById(transactionId);
        
        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new InvalidTransactionException("Only pending transactions can be rejected");
        }
        
        transaction.setStatus(TransactionStatus.CANCELLED);
        transaction.setRemarks(reason);
        transaction.setProcessedBy(rejector);
        transaction.setProcessedAt(LocalDateTime.now());
        
        Transaction updatedTransaction = transactionRepository.save(transaction);
        return TransactionMapper.toResponse(updatedTransaction);
    }
    
    @Override
    public TransactionResponse completeTransaction(Long transactionId, User processor) {
        Transaction transaction = getTransactionEntityById(transactionId);
        
        if (transaction.getStatus() != TransactionStatus.COMPLETED && transaction.getStatus() != TransactionStatus.PENDING) {
            throw new InvalidTransactionException("Transaction cannot be completed");
        }
        
        return processTransaction(transactionId, processor);
    }
    
    @Override
    public TransactionResponse failTransaction(Long transactionId, String reason, User processor) {
        Transaction transaction = getTransactionEntityById(transactionId);
        
        transaction.setStatus(TransactionStatus.FAILED);
        transaction.setRemarks(reason);
        transaction.setProcessedBy(processor);
        transaction.setProcessedAt(LocalDateTime.now());
        
        Transaction updatedTransaction = transactionRepository.save(transaction);
        return TransactionMapper.toResponse(updatedTransaction);
    }
    
    // ========== TRANSACTION REVERSAL ==========
    
    @Override
    public TransactionResponse reverseTransaction(Long originalTransactionId, String reason, User user) {
        Transaction originalTransaction = getTransactionEntityById(originalTransactionId);
        
        if (originalTransaction.getStatus() != TransactionStatus.COMPLETED) {
            throw new InvalidTransactionException("Only completed transactions can be reversed");
        }
        
        if (originalTransaction.getIsReversal()) {
            throw new InvalidTransactionException("Cannot reverse a reversal transaction");
        }
        
        // Generate reversal reference
        String reversalReference = generateTransactionReference(TransactionType.REFUND);
        
        // Create reversal transaction (swap from/to accounts and negate amount)
        Transaction reversal = Transaction.builder()
                .transactionReference(reversalReference)
                .transactionType(TransactionType.REFUND)
                .status(TransactionStatus.PENDING)
                .fromAccount(originalTransaction.getToAccount())
                .toAccount(originalTransaction.getFromAccount())
                .amount(originalTransaction.getAmount())
                .transactionFee(BigDecimal.ZERO) // No fee for reversals
                .serviceCharge(BigDecimal.ZERO)
                .totalAmount(originalTransaction.getAmount())
                .description("Reversal of " + originalTransaction.getTransactionReference())
                .remarks(reason)
                .initiatedBy(user)
                .originalTransaction(originalTransaction)
                .transactionChannel("SYSTEM")
                .isReversal(true)
                .reversalReason(reason)
                .build();
        
        Transaction savedReversal = transactionRepository.save(reversal);
        
        // Process the reversal immediately
        return processTransaction(savedReversal.getTransactionId(), user);
    }
    
    // ========== UTILITY METHODS ==========
    
    @Override
    public BigDecimal calculateTransactionFee(BigDecimal amount, TransactionType transactionType) {
        BigDecimal fee = BigDecimal.ZERO;
        
        switch (transactionType) {
            case TRANSFER:
                fee = amount.multiply(TRANSFER_FEE_RATE);
                if (fee.compareTo(MIN_TRANSFER_FEE) < 0) fee = MIN_TRANSFER_FEE;
                if (fee.compareTo(MAX_TRANSFER_FEE) > 0) fee = MAX_TRANSFER_FEE;
                break;
            case PAYMENT:
                fee = amount.multiply(PAYMENT_FEE_RATE);
                if (fee.compareTo(MIN_TRANSFER_FEE) < 0) fee = MIN_TRANSFER_FEE;
                if (fee.compareTo(MAX_TRANSFER_FEE) > 0) fee = MAX_TRANSFER_FEE;
                break;
            case WITHDRAWAL:
                fee = CASH_TRANSACTION_FEE;
                break;
            case DEPOSIT:
            case REFUND:
            default:
                fee = BigDecimal.ZERO;
                break;
        }
        
        return fee;
    }
    
    @Override
    public boolean validateTransactionRequest(Account fromAccount, Account toAccount, BigDecimal amount, User user) {
        // Basic validation
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        // For withdrawals/transfers, check from account
        if (fromAccount != null) {
            if (!accountService.isAccountActiveForTransactions(fromAccount.getAccountId())) {
                return false;
            }
            
            // Customer can only use their own accounts
            if (user.getRole() == UserRole.CUSTOMER) {
                if (!accountService.canUserAccessAccount(fromAccount.getAccountId(), user)) {
                    return false;
                }
            }
        }
        
        // For deposits/transfers, check to account
        if (toAccount != null) {
            if (!accountService.isAccountActiveForTransactions(toAccount.getAccountId())) {
                return false;
            }
        }
        
        return true;
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private boolean isInternalTransfer(Account fromAccount, Account toAccount) {
        // Internal transfers are between accounts in the same bank
        // For now, all accounts are internal
        return fromAccount != null && toAccount != null;
    }
    
    private TransactionResponse processInternalTransfer(Transaction transaction, User user) {
        // For internal transfers, we can process immediately
        return processTransaction(transaction.getTransactionId(), user);
    }
    
    @Override
    public String generateTransactionReference(TransactionType transactionType) {
        String prefix = getTransactionTypePrefix(transactionType);
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        String random = String.format("%04d", new Random().nextInt(10000));
        
        String reference = prefix + timestamp + random;
        
        // Ensure uniqueness
        while (!isTransactionReferenceUnique(reference)) {
            random = String.format("%04d", new Random().nextInt(10000));
            reference = prefix + timestamp + random;
        }
        
        return reference;
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private boolean isUserOwnTransaction(Transaction transaction, User user) {
        // Check if user owns the from account or to account
        boolean ownsFromAccount = transaction.getFromAccount() != null &&
                                transaction.getFromAccount().getUser() != null &&
                                transaction.getFromAccount().getUser().getUserId().equals(user.getUserId());
        
        boolean ownsToAccount = transaction.getToAccount() != null &&
                              transaction.getToAccount().getUser() != null &&
                              transaction.getToAccount().getUser().getUserId().equals(user.getUserId());
        
        // Check if user initiated the transaction
        boolean initiatedByUser = transaction.getInitiatedBy() != null &&
                                transaction.getInitiatedBy().getUserId().equals(user.getUserId());
        
        return ownsFromAccount || ownsToAccount || initiatedByUser;
    }
    
    private String getTransactionTypePrefix(TransactionType transactionType) {
        switch (transactionType) {
            case TRANSFER: return "TRF";
            case DEPOSIT: return "DEP";
            case WITHDRAWAL: return "WDL";
            case PAYMENT: return "PAY";
            case REFUND: return "REF";
            default: return "TXN";
        }
    }
}