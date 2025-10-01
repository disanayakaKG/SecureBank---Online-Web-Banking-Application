package com.bank.online_web_bank.service.impl;

import com.bank.online_web_bank.dto.request.TransferMoneyRequest;
import com.bank.online_web_bank.dto.request.TransferRequest;
import com.bank.online_web_bank.dto.response.TransactionResponse;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.enums.TransactionStatus;
import com.bank.online_web_bank.enums.TransactionType;
import com.bank.online_web_bank.exception.custom.InvalidTransactionException;
import com.bank.online_web_bank.exception.custom.InsufficientBalanceException;
import com.bank.online_web_bank.mapper.TransactionMapper;
import com.bank.online_web_bank.repository.TransactionRepository;
import com.bank.online_web_bank.service.TransactionService;
import com.bank.online_web_bank.service.AccountService;
import com.bank.online_web_bank.service.AuditLogService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service  
@Transactional
public class TransactionServiceImpl implements TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private AuditLogService auditLogService;
    
    @Autowired
    private com.bank.online_web_bank.repository.UserRepository userRepository;
    
    @Autowired
    private com.bank.online_web_bank.repository.AccountRepository accountRepository;
    
    // Transaction fee configuration
    private static final BigDecimal EXTERNAL_TRANSFER_FEE = new BigDecimal("25.00"); // LKR 25 for external transfers
    private static final BigDecimal INTERNAL_TRANSFER_FEE = BigDecimal.ZERO; // Free for internal transfers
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
                .orElseThrow(() -> new RuntimeException("Transaction not found with ID: " + transactionId));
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
        Page<Transaction> transactions = transactionRepository.findByFromAccountOrToAccount(account, account, pageable);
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
        Page<Transaction> transactions = transactionRepository.findTransactionsByUserId(userId, pageable);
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
        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE); // Get all records
        Page<Transaction> transactions = transactionRepository.findByInitiatedByAndStatusOrderByCreatedAtDesc(
            initiatedBy.getUserId(), status, pageable);
        return transactions.getContent().stream()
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
        Transaction transaction = transactionRepository.findById(transactionId).orElse(null);
        if (transaction == null) return false;
        
        return (transaction.getFromAccount() != null && 
                transaction.getFromAccount().getUser().getUserId().equals(user.getUserId())) ||
               (transaction.getToAccount() != null && 
                transaction.getToAccount().getUser().getUserId().equals(user.getUserId())) ||
               (transaction.getInitiatedBy() != null && 
                transaction.getInitiatedBy().getUserId().equals(user.getUserId()));
    }
    
    // ========== TRANSACTION CREATION ==========
    
    @Override
    public TransactionResponse createTransfer(Account fromAccount, Account toAccount, BigDecimal amount, String description, User user) {
        // Validate transaction request
        if (!validateTransactionRequest(fromAccount, toAccount, amount, user)) {
            throw new InvalidTransactionException("Invalid transfer request");
        }
        
        // Calculate fees (internal transfers are free)
        BigDecimal transactionFee = INTERNAL_TRANSFER_FEE; // Always free for internal transfers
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
        
        // Calculate fees (external payments have fixed fee)
        BigDecimal transactionFee = EXTERNAL_TRANSFER_FEE; // Always LKR 25 for external payments
        BigDecimal totalAmount = amount.add(transactionFee);
        
        // Check sufficient balance including fees
        if (!accountService.hasSufficientBalance(fromAccount.getAccountId(), totalAmount)) {
            throw new InvalidTransactionException("Insufficient balance for payment including fees");
        }
        
        // Generate transaction reference
        String transactionReference = generateTransactionReference(TransactionType.PAYMENT);
        
        // Check if high-value transaction requires approval (LKR 200,000+)
        BigDecimal highValueThreshold = new BigDecimal("200000");
        TransactionStatus initialStatus = amount.compareTo(highValueThreshold) >= 0 ? 
            TransactionStatus.REQUIRES_APPROVAL : TransactionStatus.PENDING;
        
        // Create transaction entity
        Transaction transaction = Transaction.builder()
                .transactionReference(transactionReference)
                .transactionType(TransactionType.PAYMENT)
                .status(initialStatus)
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
        
        // Add high-value transaction note
        if (initialStatus == TransactionStatus.REQUIRES_APPROVAL) {
            transaction.setRemarks("HIGH-VALUE TRANSACTION: Requires cashier approval (Amount: LKR " + 
                amount.toPlainString() + ")");
        }
        
        // Save transaction
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Process immediately only if it doesn't require approval
        if (initialStatus == TransactionStatus.PENDING) {
            return processTransaction(savedTransaction.getTransactionId(), user);
        } else {
            // Return transaction response for approval workflow
            return TransactionMapper.toResponse(savedTransaction);
        }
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
                
                // Update from account balance in transaction
                Account updatedFromAccount = accountService.getAccountEntityById(transaction.getFromAccount().getAccountId());
                transaction.setFromAccountBalance(updatedFromAccount.getBalance());
            }
            
            if (transaction.getToAccount() != null) {
                accountService.creditAccount(
                    transaction.getToAccount().getAccountId(), 
                    transaction.getAmount(), 
                    "Transaction: " + transaction.getTransactionReference(), 
                    processor
                );
                
                // Update to account balance in transaction
                Account updatedToAccount = accountService.getAccountEntityById(transaction.getToAccount().getAccountId());
                transaction.setToAccountBalance(updatedToAccount.getBalance());
            }
            
            // Update transaction status
            transaction.setStatus(TransactionStatus.COMPLETED);
            transaction.setProcessedBy(processor);
            transaction.setProcessedAt(LocalDateTime.now());
            
            Transaction updatedTransaction = transactionRepository.save(transaction);
            
            // Log successful transaction
            auditLogService.logTransactionStatusChanged(updatedTransaction, "PENDING", "COMPLETED", 
                "Transaction processed successfully", processor, null);
            
            log.info("Transaction processed successfully: {}", transaction.getTransactionReference());
            return TransactionMapper.toResponse(updatedTransaction);
            
        } catch (Exception e) {
            log.error("Transaction processing failed: {}", e.getMessage());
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
    public TransactionResponse approveTransaction(Long transactionId, User approver, String comments) {
        Transaction transaction = getTransactionEntityById(transactionId);
        
        if (transaction.getStatus() != TransactionStatus.REQUIRES_APPROVAL && transaction.getStatus() != TransactionStatus.PENDING) {
            throw new InvalidTransactionException("Only transactions requiring approval can be approved");
        }
        
        // Add approval comments to remarks BEFORE processing
        if (comments != null && !comments.trim().isEmpty()) {
            String existingRemarks = transaction.getRemarks();
            String approvalComment = "APPROVED by " + approver.getFirstName() + " " + approver.getLastName() + ": " + comments;
            transaction.setRemarks(existingRemarks != null ? existingRemarks + " | " + approvalComment : approvalComment);
        }
        
        // Set approved by info
        transaction.setApprovedBy(approver);
        transaction.setStatus(TransactionStatus.PENDING); // Set to pending for processing
        
        // Save the approval info first
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Now actually process the transaction (transfer money between accounts)
        return processTransaction(savedTransaction.getTransactionId(), approver);
    }
    
    @Override
    public TransactionResponse rejectTransaction(Long transactionId, User rejector, String reason) {
        Transaction transaction = getTransactionEntityById(transactionId);
        
        if (transaction.getStatus() != TransactionStatus.REQUIRES_APPROVAL && transaction.getStatus() != TransactionStatus.PENDING) {
            throw new InvalidTransactionException("Only transactions requiring approval can be rejected");
        }
        
        transaction.setStatus(TransactionStatus.CANCELLED);
        transaction.setProcessedBy(rejector);
        transaction.setProcessedAt(LocalDateTime.now());
        
        // Add rejection reason to remarks
        String rejectionComment = "REJECTED by " + rejector.getFirstName() + " " + rejector.getLastName() + ": " + reason;
        String existingRemarks = transaction.getRemarks();
        transaction.setRemarks(existingRemarks != null ? existingRemarks + " | " + rejectionComment : rejectionComment);
        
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
    
    // ========== MISSING TRANSFER MONEY IMPLEMENTATION ==========
    
    @Override
    public TransactionResponse createTransfer(TransferMoneyRequest request, User currentUser) {
        try {
            log.info("Creating transfer for user: {} amount: {}", currentUser.getEmail(), request.getAmount());
            
            // Validate request
            if (!validateTransferRequest(request, currentUser)) {
                throw new InvalidTransactionException("Invalid transfer request");
            }
            
            // Get accounts
            Account fromAccount = accountService.getAccountEntityById(request.getFromAccountId());
            Account toAccount = null;
            
            // Determine transfer type and get destination account
            if (request.isInternalTransfer()) {
                toAccount = accountService.getAccountEntityById(request.getToAccountId());
                return processInternalTransfer(fromAccount, toAccount, request, currentUser);
            } else if (request.isExternalTransfer()) {
                return processExternalTransfer(fromAccount, request, currentUser);
            } else {
                throw new InvalidTransactionException("Invalid transfer destination");
            }
            
        } catch (Exception e) {
            log.error("Transfer creation failed: {}", e.getMessage());
            throw new InvalidTransactionException("Transfer failed: " + e.getMessage(), e);
        }
    }
    
    // ========== PRIVATE HELPER METHODS FOR TRANSFER ==========
    
    private boolean validateTransferRequest(TransferMoneyRequest request, User user) {
        // Basic validation
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        // Check if user owns the from account
        if (!accountService.canUserAccessAccount(request.getFromAccountId(), user)) {
            return false;
        }
        
        // Check account status
        if (!accountService.isAccountActiveForTransactions(request.getFromAccountId())) {
            return false;
        }
        
        // Validate destination
        return request.hasValidDestination();
    }
    
    private TransactionResponse processInternalTransfer(Account fromAccount, Account toAccount, 
                                                       TransferMoneyRequest request, User user) {
        // Check if this is an own account transfer (same user/customer)
        boolean isOwnAccountTransfer = fromAccount.getUser().getUserId().equals(toAccount.getUser().getUserId());
        
        // Calculate fees - own account transfers are free, others have 0.1% fee
        BigDecimal transactionFee;
        if (isOwnAccountTransfer) {
            transactionFee = INTERNAL_TRANSFER_FEE; // Free for internal transfers
        } else {
            transactionFee = EXTERNAL_TRANSFER_FEE; // Fixed fee for external transfers
        }
        BigDecimal totalAmount = request.getAmount().add(transactionFee);
        
        // Check sufficient balance
        if (!accountService.hasSufficientBalance(fromAccount.getAccountId(), totalAmount)) {
            throw new InsufficientBalanceException(totalAmount, fromAccount.getAvailableBalance());
        }
        
        // Generate transaction reference
        String transactionReference = generateTransactionReference(TransactionType.TRANSFER);
        
        // Check if high-value transaction requires approval (LKR 200,000+)
        BigDecimal highValueThreshold = new BigDecimal("200000");
        TransactionStatus initialStatus = request.getAmount().compareTo(highValueThreshold) >= 0 ? 
            TransactionStatus.REQUIRES_APPROVAL : TransactionStatus.PENDING;
        
        // Create transaction
        Transaction transaction = Transaction.builder()
                .transactionReference(transactionReference)
                .transactionType(TransactionType.TRANSFER)
                .status(initialStatus)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .amount(request.getAmount())
                .transactionFee(transactionFee)
                .serviceCharge(BigDecimal.ZERO)
                .totalAmount(totalAmount)
                .description(request.getDescription() != null ? request.getDescription() : "Internal Transfer")
                .initiatedBy(user)
                .transactionChannel("WEB")
                .isReversal(false)
                .build();
        
        // Add high-value transaction note
        if (initialStatus == TransactionStatus.REQUIRES_APPROVAL) {
            transaction.setRemarks("HIGH-VALUE TRANSACTION: Requires cashier approval (Amount: LKR " + 
                request.getAmount().toPlainString() + ")");
        }
        
        // Save transaction
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Process immediately only if it doesn't require approval
        if (initialStatus == TransactionStatus.PENDING) {
            return processTransaction(savedTransaction.getTransactionId(), user);
        } else {
            // Return transaction response for approval workflow
            return TransactionMapper.toResponse(savedTransaction);
        }
    }
    
    private TransactionResponse processExternalTransfer(Account fromAccount, TransferMoneyRequest request, User user) {
        // Calculate fees (fixed LKR 25 for external transfers)
        BigDecimal transactionFee = EXTERNAL_TRANSFER_FEE; // LKR 25.00
        BigDecimal totalAmount = request.getAmount().add(transactionFee);
        
        // Check sufficient balance
        if (!accountService.hasSufficientBalance(fromAccount.getAccountId(), totalAmount)) {
            throw new InsufficientBalanceException(totalAmount, fromAccount.getAvailableBalance());
        }
        
        // Generate transaction reference
        String transactionReference = generateTransactionReference(TransactionType.PAYMENT);
        
        // Check if high-value transaction requires approval (LKR 200,000+)
        BigDecimal highValueThreshold = new BigDecimal("200000");
        TransactionStatus initialStatus = request.getAmount().compareTo(highValueThreshold) >= 0 ? 
            TransactionStatus.REQUIRES_APPROVAL : TransactionStatus.PENDING;
        
        // Create external transfer transaction
        Transaction transaction = Transaction.builder()
                .transactionReference(transactionReference)
                .transactionType(TransactionType.PAYMENT)
                .status(initialStatus)
                .fromAccount(fromAccount)
                .amount(request.getAmount())
                .transactionFee(transactionFee)
                .serviceCharge(BigDecimal.ZERO)
                .totalAmount(totalAmount)
                .description(request.getDescription() != null ? request.getDescription() : "External Transfer")
                .beneficiaryAccount(request.getExternalAccountNumber())
                .beneficiaryName(request.getBeneficiaryName())
                .beneficiaryBank(request.getExternalBankName())
                .initiatedBy(user)
                .transactionChannel("WEB")
                .isReversal(false)
                .build();
        
        // Add high-value transaction note
        if (initialStatus == TransactionStatus.REQUIRES_APPROVAL) {
            transaction.setRemarks("HIGH-VALUE TRANSACTION: Requires cashier approval (Amount: LKR " + 
                request.getAmount().toPlainString() + ")");
        }
        
        // Save transaction
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Log audit
        auditLogService.logTransactionCreated(savedTransaction, user, null);
        
        // Process immediately only if it doesn't require approval
        if (initialStatus == TransactionStatus.PENDING) {
            return processTransaction(savedTransaction.getTransactionId(), user);
        } else {
            // Return transaction response for approval workflow
            return TransactionMapper.toResponse(savedTransaction);
        }
    }
    

    
    // ========== FIX DATE RANGE METHODS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = transactionRepository.findTransactionsByDateRange(startDate, endDate);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getProcessedTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = transactionRepository.findProcessedTransactionsByDateRange(startDate, endDate);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByStatusAndDateRange(TransactionStatus status, 
                                                                        LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = transactionRepository.findTransactionsByStatusAndDateRange(status, startDate, endDate);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== FIX HIGH VALUE TRANSACTIONS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getHighValueTransactions(BigDecimal threshold, TransactionStatus status) {
        List<Transaction> transactions = transactionRepository.findHighValueTransactions(threshold, status);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== FIX PENDING APPROVALS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getPendingApprovalTransactions() {
        List<Transaction> transactions = transactionRepository.findByStatusAndApprovedByIsNullOrderByCreatedAtAsc(
            TransactionStatus.REQUIRES_APPROVAL);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsApprovedBy(User approvedBy) {
        List<Transaction> transactions = transactionRepository.findByApprovedByOrderByCreatedAtDesc(approvedBy);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== FIX COUNT METHODS ==========
    
    @Override
    @Transactional(readOnly = true)
    public long countTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate) {
        return transactionRepository.countTransactionsInPeriod(startDate, endDate);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countCompletedTransactionsInPeriod(LocalDateTime startDate, LocalDateTime endDate) {
        return transactionRepository.countCompletedTransactionsInPeriod(startDate, endDate);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Double getAverageProcessingTimeSeconds() {
        Double avgTime = transactionRepository.getAverageProcessingTimeSeconds();
        return avgTime != null ? avgTime : 0.0;
    }
    
    // ========== FIX DAILY/MONTHLY REPORTS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByDate(String date) {
        List<Transaction> transactions = transactionRepository.findTransactionsByDate(date);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByMonth(int year, int month) {
        List<Transaction> transactions = transactionRepository.findTransactionsByMonth(year, month);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== FIX RECENT TRANSACTIONS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getRecentTransactions() {
        List<Transaction> transactions = transactionRepository.findTop10ByOrderByCreatedAtDesc();
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getRecentTransactionsByStatus(TransactionStatus status) {
        List<Transaction> transactions = transactionRepository.findTop5ByStatusOrderByCreatedAtAsc(status);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    // ========== FIX COUNT BY CRITERIA ==========
    
    @Override
    @Transactional(readOnly = true)
    public long countTransactionsByStatus(TransactionStatus status) {
        return transactionRepository.countByStatus(status);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countTransactionsByType(TransactionType transactionType) {
        return transactionRepository.countByTransactionType(transactionType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countTransactionsByChannel(String transactionChannel) {
        return transactionRepository.countByTransactionChannel(transactionChannel);
    }
    
    // ========== FIX FRAUD DETECTION ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByIPAndDateRange(String ipAddress, 
                                                                    LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = transactionRepository.findByIpAddressAndCreatedAtBetweenOrderByCreatedAtDesc(
            ipAddress, startDate, endDate);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countUserTransactionsSince(User user, LocalDateTime sinceDate) {
        return transactionRepository.countUserTransactionsSince(user, sinceDate);
    }
    
    // ========== FIX BALANCE VERIFICATION ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAccountTransactionsForBalanceCheck(Account account) {
        List<Transaction> transactions = transactionRepository.findAccountTransactionsForBalanceCheck(account);
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .collect(Collectors.toList());
    }
    
        // ========== FIX ALL TRANSACTIONS ==========
        
        @Override
        @Transactional(readOnly = true)
        public List<TransactionResponse> getAllTransactions() {
            List<Transaction> transactions = transactionRepository.findAll();
            return transactions.stream()
                    .map(TransactionMapper::toResponse)
                    .collect(Collectors.toList());
        }
        
        // ========== PRIVATE HELPER METHODS ==========
        
        public boolean validateTransactionRequest(Account fromAccount, Account toAccount, BigDecimal amount, User user) {
            // Amount validation
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return false;
            }
            
            // User validation
            if (user == null) {
                return false;
            }
            
            // Account access validation
            if (fromAccount != null && !accountService.canUserAccessAccount(fromAccount.getAccountId(), user)) {
                return false;
            }
            
            if (toAccount != null && fromAccount != null && fromAccount.equals(toAccount)) {
                return false; // Cannot transfer to same account
            }
            
            return true;
        }
        
        public BigDecimal calculateTransactionFee(BigDecimal amount, TransactionType transactionType) {
            BigDecimal fee = BigDecimal.ZERO;
            
            switch (transactionType) {
                case TRANSFER:
                    // Internal transfers are free
                    fee = INTERNAL_TRANSFER_FEE;
                    break;
                case PAYMENT:
                    // External payments/transfers have fixed fee
                    fee = EXTERNAL_TRANSFER_FEE;
                    break;
                case WITHDRAWAL:
                case DEPOSIT:
                    fee = CASH_TRANSACTION_FEE;
                    break;
                default:
                    fee = BigDecimal.ZERO;
            }
            
            return fee;
        }
        
        public String generateTransactionReference(TransactionType transactionType) {
            String prefix = transactionType.name().substring(0, 3).toUpperCase();
            String timestamp = String.valueOf(System.currentTimeMillis());
            String random = String.valueOf(new Random().nextInt(1000));
            return prefix + timestamp + random;
        }
        
        private boolean isInternalTransfer(Account fromAccount, Account toAccount) {
            return fromAccount != null && toAccount != null;
        }
        
        private TransactionResponse processInternalTransfer(Transaction transaction, User processor) {
            return processTransaction(transaction.getTransactionId(), processor);
        }

        @Override
        public TransactionResponse createLoanPayment(Account fromAccount, Long loanId, BigDecimal amount, User currentUser) {
            try {
            log.info("Creating loan payment for user: {} amount: {} loanId: {}", 
                currentUser.getEmail(), amount, loanId);
            
            // Validate loan payment request
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidTransactionException("Invalid loan payment amount");
            }
            
            if (fromAccount == null) {
                throw new InvalidTransactionException("Source account is required for loan payment");
            }
            
            // Check if user owns the from account
            if (!accountService.canUserAccessAccount(fromAccount.getAccountId(), currentUser)) {
                throw new InvalidTransactionException("User does not have access to the source account");
            }
            
            // Check account status
            if (!accountService.isAccountActiveForTransactions(fromAccount.getAccountId())) {
                throw new InvalidTransactionException("Source account is not active for transactions");
            }
            
            // Calculate fees for loan payment
            BigDecimal transactionFee = BigDecimal.ZERO; // Usually no fee for loan payments
            BigDecimal totalAmount = amount.add(transactionFee);
            
            // Check sufficient balance
            if (!accountService.hasSufficientBalance(fromAccount.getAccountId(), totalAmount)) {
                throw new InsufficientBalanceException(totalAmount, fromAccount.getAvailableBalance());
            }
            
            // Generate transaction reference
            String transactionReference = generateTransactionReference(TransactionType.PAYMENT);
            
            // Create loan payment transaction
            Transaction transaction = Transaction.builder()
                .transactionReference(transactionReference)
                .transactionType(TransactionType.PAYMENT)
                .status(TransactionStatus.PENDING)
                .fromAccount(fromAccount)
                .amount(amount)
                .transactionFee(transactionFee)
                .serviceCharge(BigDecimal.ZERO)
                .totalAmount(totalAmount)
                .description("Loan Payment - Loan ID: " + loanId)
                .fromAccountBalance(fromAccount.getBalance())
                .initiatedBy(currentUser)
                .transactionChannel("WEB")
                .isReversal(false)
                .build();
            
            // Save transaction
            Transaction savedTransaction = transactionRepository.save(transaction);
            
            // Process the loan payment immediately
            TransactionResponse response = processTransaction(savedTransaction.getTransactionId(), currentUser);
            
            // Log audit
            auditLogService.logTransactionCreated(savedTransaction, currentUser, 
                "Loan payment created for loan ID: " + loanId);
            
            log.info("Loan payment created successfully: {}", savedTransaction.getTransactionReference());
            return response;
            
            } catch (Exception e) {
            log.error("Loan payment creation failed: {}", e.getMessage());
            throw new InvalidTransactionException("Loan payment failed: " + e.getMessage(), e);
            }
        }

    // ========== NEW TRANSACTION METHODS ==========
    
    @Override
    @Transactional
    public TransactionResponse transferMoney(TransferRequest request, User user) {
        try {
            // Get accounts by account IDs
            Account fromAccount = accountRepository.findById(request.getFromAccountId())
                .orElseThrow(() -> new IllegalArgumentException("From account not found"));
            
            Account toAccount = accountRepository.findById(request.getToAccountId())
                .orElseThrow(() -> new IllegalArgumentException("To account not found"));
            
            // Validate ownership
            if (!fromAccount.getUser().getUserId().equals(user.getUserId())) {
                throw new IllegalArgumentException("You can only transfer from your own accounts");
            }
            
            // Validate balance
            if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
                throw new IllegalArgumentException("Insufficient balance");
            }
            
            // Create transaction
            Transaction transaction = Transaction.builder()
                .transactionReference(generateTransactionReference(TransactionType.TRANSFER))
                .transactionType(TransactionType.TRANSFER)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .amount(request.getAmount())
                .totalAmount(request.getAmount())
                .description(request.getDescription())
                .initiatedBy(user)
                .status(TransactionStatus.PENDING)
                .transactionChannel("WEB")
                .createdAt(LocalDateTime.now())
                .build();
            
            // Save and process
            transaction = transactionRepository.save(transaction);
            
            // Update balances
            fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
            toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
            
            accountRepository.save(fromAccount);
            accountRepository.save(toAccount);
            
            // Update transaction status
            transaction.setStatus(TransactionStatus.COMPLETED);
            transaction.setProcessedAt(LocalDateTime.now());
            transaction = transactionRepository.save(transaction);
            
            return TransactionMapper.toResponse(transaction);
            
        } catch (Exception e) {
            log.error("Transfer failed: {}", e.getMessage());
            throw new RuntimeException("Transfer failed: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public TransactionResponse processCashDeposit(Long accountId, BigDecimal amount, String description, User staff) {
        try {
            Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            
            // Create transaction
            Transaction transaction = Transaction.builder()
                .transactionReference(generateTransactionReference(TransactionType.DEPOSIT))
                .transactionType(TransactionType.DEPOSIT)
                .toAccount(account)
                .amount(amount)
                .totalAmount(amount)
                .description(description)
                .initiatedBy(staff)
                .processedBy(staff)
                .status(TransactionStatus.COMPLETED)
                .transactionChannel("TELLER")
                .createdAt(LocalDateTime.now())
                .processedAt(LocalDateTime.now())
                .build();
            
            // Update balance
            account.setBalance(account.getBalance().add(amount));
            accountRepository.save(account);
            
            // Save transaction
            transaction = transactionRepository.save(transaction);
            
            return TransactionMapper.toResponse(transaction);
            
        } catch (Exception e) {
            log.error("Cash deposit failed: {}", e.getMessage());
            throw new RuntimeException("Cash deposit failed: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public TransactionResponse processCashWithdrawal(Long accountId, BigDecimal amount, String description, User staff) {
        try {
            Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            
            // Check balance
            if (account.getBalance().compareTo(amount) < 0) {
                throw new IllegalArgumentException("Insufficient balance");
            }
            
            // Create transaction
            Transaction transaction = Transaction.builder()
                .transactionReference(generateTransactionReference(TransactionType.WITHDRAWAL))
                .transactionType(TransactionType.WITHDRAWAL)
                .fromAccount(account)
                .amount(amount)
                .totalAmount(amount)
                .description(description)
                .initiatedBy(staff)
                .processedBy(staff)
                .status(TransactionStatus.COMPLETED)
                .transactionChannel("TELLER")
                .createdAt(LocalDateTime.now())
                .processedAt(LocalDateTime.now())
                .build();
            
            // Update balance
            account.setBalance(account.getBalance().subtract(amount));
            accountRepository.save(account);
            
            // Save transaction
            transaction = transactionRepository.save(transaction);
            
            return TransactionMapper.toResponse(transaction);
            
        } catch (Exception e) {
            log.error("Cash withdrawal failed: {}", e.getMessage());
            throw new RuntimeException("Cash withdrawal failed: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getUserTransactionHistory(Long userId, Long accountId, String type, Pageable pageable) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            Page<Transaction> transactions;
            
            if (accountId != null) {
                // Get transactions for specific account
                Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new IllegalArgumentException("Account not found"));
                
                // Verify user owns the account
                if (!account.getUser().getUserId().equals(userId)) {
                    throw new IllegalArgumentException("Access denied to account transactions");
                }
                
                transactions = transactionRepository.findByFromAccountOrToAccount(account, account, pageable);
            } else {
                // Get all user transactions
                transactions = transactionRepository.findByInitiatedByOrderByCreatedAtDesc(user, pageable);
            }
            
            return transactions.map(TransactionMapper::toResponse);
            
        } catch (Exception e) {
            log.error("Failed to get transaction history: {}", e.getMessage());
            throw new RuntimeException("Failed to get transaction history: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(Long transactionId, Long userId) {
        try {
            Transaction transaction = getTransactionEntityById(transactionId);
            
            // Verify user has access to this transaction
            boolean hasAccess = false;
            if (transaction.getFromAccount() != null && transaction.getFromAccount().getUser().getUserId().equals(userId)) {
                hasAccess = true;
            }
            if (transaction.getToAccount() != null && transaction.getToAccount().getUser().getUserId().equals(userId)) {
                hasAccess = true;
            }
            
            if (!hasAccess) {
                throw new IllegalArgumentException("Access denied to transaction details");
            }
            
            return TransactionMapper.toResponse(transaction);
            
        } catch (Exception e) {
            log.error("Get transaction by ID failed: {}", e.getMessage());
            throw new RuntimeException("Failed to retrieve transaction: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAllTransactionsForStaff(String status, String type, Pageable pageable) {
        try {
            Page<Transaction> transactions = transactionRepository.findAll(pageable);
            return transactions.map(TransactionMapper::toResponse);
            
        } catch (Exception e) {
            log.error("Get all transactions for staff failed: {}", e.getMessage());
            throw new RuntimeException("Failed to retrieve transactions: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public TransactionResponse cancelTransaction(Long transactionId, Long userId, String reason) {
        try {
            Transaction transaction = getTransactionEntityById(transactionId);
            
            // Verify user has access
            boolean hasAccess = false;
            if (transaction.getFromAccount() != null && transaction.getFromAccount().getUser().getUserId().equals(userId)) {
                hasAccess = true;
            }
            if (transaction.getToAccount() != null && transaction.getToAccount().getUser().getUserId().equals(userId)) {
                hasAccess = true;
            }
            
            if (!hasAccess) {
                throw new IllegalArgumentException("Access denied to cancel transaction");
            }
            
            // Cancel the transaction
            transaction.setStatus(TransactionStatus.CANCELLED);
            transaction.setReversalReason(reason);
            
            Transaction savedTransaction = transactionRepository.save(transaction);
            return TransactionMapper.toResponse(savedTransaction);
            
        } catch (Exception e) {
            log.error("Cancel transaction failed: {}", e.getMessage());
            throw new RuntimeException("Failed to cancel transaction: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTransactionStatistics(Long userId, String period) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            Map<String, Object> stats = new HashMap<>();
            
            // Get user transactions
            List<Transaction> allTransactions = transactionRepository.findByUserOrderByCreatedAtDesc(user);
            stats.put("totalTransactions", allTransactions.size());
            
            // Calculate amounts
            BigDecimal totalSent = allTransactions.stream()
                .filter(t -> t.getFromAccount() != null && t.getFromAccount().getUser().getUserId().equals(userId))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalReceived = allTransactions.stream()
                .filter(t -> t.getToAccount() != null && t.getToAccount().getUser().getUserId().equals(userId))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            stats.put("totalSent", totalSent);
            stats.put("totalReceived", totalReceived);
            stats.put("period", period);
            
            return stats;
            
        } catch (Exception e) {
            log.error("Failed to get transaction statistics: {}", e.getMessage());
            throw new RuntimeException("Failed to get transaction statistics: " + e.getMessage());
        }
    }

}
