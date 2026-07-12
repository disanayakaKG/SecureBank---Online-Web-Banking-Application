package com.bank.online_web_bank.controller.api;

import com.bank.online_web_bank.dto.request.UpdateProfileRequest;
import com.bank.online_web_bank.dto.request.UpdateBeneficiaryRequest;
import com.bank.online_web_bank.dto.request.LoanApplicationRequest;
import com.bank.online_web_bank.dto.request.CreateSupportTicketRequest;
import com.bank.online_web_bank.dto.request.AddBeneficiaryRequest;
import com.bank.online_web_bank.dto.response.ApiResponse;
import com.bank.online_web_bank.dto.response.BeneficiaryResponse;
import com.bank.online_web_bank.dto.response.SupportTicketResponse;
import com.bank.online_web_bank.dto.response.KYCDocumentResponse;
import com.bank.online_web_bank.dto.response.UserResponse;
import com.bank.online_web_bank.dto.response.AccountResponse;
import com.bank.online_web_bank.dto.response.TransactionResponse;
import com.bank.online_web_bank.dto.response.LoanResponse;
import com.bank.online_web_bank.dto.response.LoanProductResponse;
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.entity.Transaction;
import com.bank.online_web_bank.entity.KYCDocument;
import com.bank.online_web_bank.enums.DocumentType;
import com.bank.online_web_bank.enums.DocumentStatus;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.enums.LoanType;
import com.bank.online_web_bank.enums.LoanStatus;
import com.bank.online_web_bank.exception.custom.ValidationException;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.service.AccountService;
import com.bank.online_web_bank.service.TransactionService;
import com.bank.online_web_bank.service.LoanService;
import com.bank.online_web_bank.service.LoanProductService;
import com.bank.online_web_bank.service.KYCDocumentService;
import com.bank.online_web_bank.service.SupportTicketService;
import com.bank.online_web_bank.service.BeneficiaryService;
import com.bank.online_web_bank.repository.TransactionRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CustomerApiController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private LoanService loanService;
    
    @Autowired
    private LoanProductService loanProductService;
    
    @Autowired
    private KYCDocumentService kycDocumentService;
    
    @Autowired
    private SupportTicketService supportTicketService;
    
    @Autowired
    private BeneficiaryService beneficiaryService;
    
    @Autowired
    private com.bank.online_web_bank.service.AccountRequestService accountRequestService;
    
    @Autowired
    private TransactionRepository transactionRepository;

    // ========== PROFILE MANAGEMENT ==========
    
    /**
     * Get Customer Profile
     * GET /api/customer/profile
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            UserResponse userResponse = userService.getUserById(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("Profile retrieved successfully")
                    .data(userResponse)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get profile failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Failed to retrieve profile")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update Customer Profile
     * PUT /api/customer/profile
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            log.info("Profile update attempt for customer: {}", userId);
            
            UserResponse updatedUser = userService.updateProfile(userId, request);
            
            return ResponseEntity.ok(
                ApiResponse.<UserResponse>builder()
                    .success(true)
                    .message("Profile updated successfully")
                    .data(updatedUser)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Profile update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Profile update failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Change Customer Password
     * PUT /api/customer/change-password
     * Customers can ONLY change their own password
     */
    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @Valid @RequestBody com.bank.online_web_bank.dto.request.ChangePasswordRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            log.info("Password change attempt for customer: {}", userId);
            
            // Validate passwords match
            if (!request.passwordsMatch()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("New passwords do not match")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Change password
            boolean success = userService.changePassword(userId, request);
            
            if (success) {
                return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                        .success(true)
                        .message("Password changed successfully")
                        .data("Password updated")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            } else {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Current password is incorrect")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
        } catch (ValidationException e) {
            log.error("Password change validation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        } catch (Exception e) {
            log.error("Password change failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Password change failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== ACCOUNT MANAGEMENT ==========
    
    /**
     * Get Customer Accounts
     * GET /api/customer/accounts
     */
    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getAccounts(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            List<AccountResponse> accounts = accountService.getCustomerAccounts(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<AccountResponse>>builder()
                    .success(true)
                    .message("Accounts retrieved successfully")
                    .data(accounts)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get accounts failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<AccountResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve accounts")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Account Details
     * GET /api/customer/accounts/{accountId}
     */
    @GetMapping("/accounts/{accountId}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountDetails(
            @PathVariable Long accountId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            AccountResponse account = accountService.getAccountById(accountId);
            
            // Verify account ownership
            if (!account.getCustomerId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<AccountResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only access your own accounts")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            return ResponseEntity.ok(
                ApiResponse.<AccountResponse>builder()
                    .success(true)
                    .message("Account details retrieved successfully")
                    .data(account)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get account details failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<AccountResponse>builder()
                    .success(false)
                    .message("Failed to retrieve account details")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Account Balance
     * GET /api/customer/accounts/{accountId}/balance
     */
    @GetMapping("/accounts/{accountId}/balance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAccountBalance(
            @PathVariable Long accountId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            Account account = accountService.getAccountEntityById(accountId);
            
            // Verify account ownership
            if (!account.getUser().getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only access your own account balance")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            Map<String, Object> balanceInfo = new HashMap<>();
            balanceInfo.put("accountNumber", account.getAccountNumber());
            balanceInfo.put("accountType", account.getAccountType());
            balanceInfo.put("balance", account.getBalance());
            balanceInfo.put("availableBalance", account.getAvailableBalance());
            balanceInfo.put("currency", "LKR");
            balanceInfo.put("lastUpdated", account.getUpdatedAt());
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Balance retrieved successfully")
                    .data(balanceInfo)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get balance failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve balance")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== ACCOUNT OPENING REQUESTS ==========

    /**
     * Submit Account Opening Request
     * POST /api/customer/accounts/requests
     */
    @PostMapping("/accounts/requests")
    public ResponseEntity<ApiResponse<com.bank.online_web_bank.dto.response.AccountRequestResponse>> createAccountRequest(
            @Valid @RequestBody com.bank.online_web_bank.dto.request.AccountRequestCreate request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            log.info("Creating account request for user: {}", userId);
            
            com.bank.online_web_bank.dto.response.AccountRequestResponse response = 
                accountRequestService.createRequest(userId, request);
            
            return ResponseEntity.ok(
                ApiResponse.<com.bank.online_web_bank.dto.response.AccountRequestResponse>builder()
                    .success(true)
                    .message("Account request submitted successfully")
                    .data(response)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        } catch (Exception e) {
            log.error("Create account request failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<com.bank.online_web_bank.dto.response.AccountRequestResponse>builder()
                    .success(false)
                    .message("Failed to submit account request")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }

    /**
     * Get Customer Account Requests
     * GET /api/customer/accounts/requests
     */
    @GetMapping("/accounts/requests")
    public ResponseEntity<ApiResponse<List<com.bank.online_web_bank.dto.response.AccountRequestResponse>>> getAccountRequests(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            log.info("Getting account requests for user: {}", userId);
            
            List<com.bank.online_web_bank.dto.response.AccountRequestResponse> response = 
                accountRequestService.getCustomerRequests(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<com.bank.online_web_bank.dto.response.AccountRequestResponse>>builder()
                    .success(true)
                    .message("Account requests retrieved successfully")
                    .data(response)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        } catch (Exception e) {
            log.error("Get account requests failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<com.bank.online_web_bank.dto.response.AccountRequestResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve account requests")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== TRANSACTION OPERATIONS ==========
    
    /**
     * Get Transaction History
     * GET /api/customer/transactions
     */
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getTransactionHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long accountId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<TransactionResponse> transactions;
            
            if (accountId != null) {
                // Verify account ownership first
                Account account = accountService.getAccountEntityById(accountId);
                if (!account.getUser().getUserId().equals(userId)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                        ApiResponse.<Page<TransactionResponse>>builder()
                            .success(false)
                            .message("Access denied")
                            .errorDetails("You can only access your own account transactions")
                            .errorCode("ACCESS_DENIED")
                            .path(httpRequest.getRequestURI())
                            .build()
                    );
                }
                transactions = transactionService.getAccountTransactions(account, pageable);
            } else {
                transactions = transactionService.getUserTransactions(userId, pageable);
            }
            
            return ResponseEntity.ok(
                ApiResponse.<Page<TransactionResponse>>builder()
                    .success(true)
                    .message("Transaction history retrieved successfully")
                    .data(transactions)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get transaction history failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Page<TransactionResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve transaction history")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Recent Transactions
     * GET /api/customer/transactions/recent
     */
    @GetMapping("/transactions/recent")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getRecentTransactions(
            @RequestParam(defaultValue = "5") int limit,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            Pageable pageable = PageRequest.of(0, limit);
            Page<TransactionResponse> transactions = transactionService.getUserTransactions(userId, pageable);
            
            return ResponseEntity.ok(
                ApiResponse.<List<TransactionResponse>>builder()
                    .success(true)
                    .message("Recent transactions retrieved successfully")
                    .data(transactions.getContent())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get recent transactions failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<TransactionResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve recent transactions")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Transaction Statistics
     * GET /api/customer/transactions/statistics
     */
    @GetMapping("/transactions/statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTransactionStatistics(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            // Get user's transactions using repository
            List<Transaction> userTransactions = transactionRepository.findByUserOrderByCreatedAtDesc(currentUser);
            
            // Calculate statistics
            BigDecimal totalReceived = BigDecimal.ZERO;
            BigDecimal totalSent = BigDecimal.ZERO;
            int totalTransactions = 0;
            int monthlyTransactions = 0;
            
            LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
            
            for (Transaction transaction : userTransactions) {
                if (transaction.getStatus() == com.bank.online_web_bank.enums.TransactionStatus.COMPLETED) {
                    totalTransactions++;
                    
                    // Check if transaction is from this month
                    if (transaction.getCreatedAt() != null && transaction.getCreatedAt().isAfter(startOfMonth)) {
                        monthlyTransactions++;
                    }
                    
                    // Calculate received (money coming into user's accounts)
                    if (transaction.getToAccount() != null && 
                        transaction.getToAccount().getUser().getUserId().equals(userId)) {
                        totalReceived = totalReceived.add(transaction.getAmount());
                    }
                    
                    // Calculate sent (money going out from user's accounts)
                    if (transaction.getFromAccount() != null && 
                        transaction.getFromAccount().getUser().getUserId().equals(userId)) {
                        totalSent = totalSent.add(transaction.getTotalAmount() != null ? 
                            transaction.getTotalAmount() : transaction.getAmount());
                    }
                }
            }
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalTransactions", totalTransactions);
            stats.put("totalReceived", totalReceived);
            stats.put("totalSent", totalSent);
            stats.put("monthlyTransactions", monthlyTransactions);
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Transaction statistics retrieved successfully")
                    .data(stats)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get transaction statistics failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve transaction statistics")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Transfer Money
     * POST /api/customer/transactions/transfer
     */
    @PostMapping("/transactions/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> transferMoney(
            @RequestBody Map<String, Object> requestData,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            // Extract transfer data from the request
            String transferMethod = (String) requestData.get("transferMethod");
            Long fromAccountId = Long.valueOf(requestData.get("fromAccountId").toString());
            BigDecimal amount = new BigDecimal(requestData.get("amount").toString());
            String description = (String) requestData.get("description");
            
            log.info("Money transfer attempt by customer: {} for amount: {} using method: {}", 
                userId, amount, transferMethod);
            
            // Get the source account
            Account fromAccount = accountService.getAccountEntityById(fromAccountId);
            
            // Verify account ownership
            if (!fromAccount.getUser().getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<TransactionResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only transfer from your own accounts")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            TransactionResponse transaction = null;
            
            // Handle different transfer methods
            switch (transferMethod) {
                case "OWN_ACCOUNT":
                    Object ownAccountIdObj = requestData.get("ownAccountId");
                    if (ownAccountIdObj == null) {
                        ownAccountIdObj = requestData.get("toAccountId");
                    }
                    if (ownAccountIdObj == null) {
                        return ResponseEntity.badRequest().body(
                            ApiResponse.<TransactionResponse>builder()
                                .success(false)
                                .message("Missing destination account ID")
                                .errorDetails("ownAccountId or toAccountId is required for own account transfers")
                                .path(httpRequest.getRequestURI())
                                .build()
                        );
                    }
                    
                    Long toAccountId = Long.valueOf(ownAccountIdObj.toString());
                    Account toAccount = accountService.getAccountEntityById(toAccountId);
                    
                    // Verify target account ownership
                    if (!toAccount.getUser().getUserId().equals(userId)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                            ApiResponse.<TransactionResponse>builder()
                                .success(false)
                                .message("Access denied")
                                .errorDetails("You can only transfer to your own accounts")
                                .errorCode("ACCESS_DENIED")
                                .path(httpRequest.getRequestURI())
                                .build()
                        );
                    }
                    
                    // Use existing createTransfer method for own account transfers
                    transaction = transactionService.createTransfer(
                        fromAccount, toAccount, amount, description, currentUser
                    );
                    break;
                    
                case "BENEFICIARY":
                    Object beneficiaryIdObj = requestData.get("beneficiaryId");
                    if (beneficiaryIdObj == null) {
                        return ResponseEntity.badRequest().body(
                            ApiResponse.<TransactionResponse>builder()
                                .success(false)
                                .message("Missing beneficiary ID")
                                .errorDetails("beneficiaryId is required for beneficiary transfers")
                                .path(httpRequest.getRequestURI())
                                .build()
                        );
                    }
                    
                    Long beneficiaryId = Long.valueOf(beneficiaryIdObj.toString());
                    // Get beneficiary details
                    var beneficiary = beneficiaryService.getBeneficiaryEntityById(beneficiaryId);
                    
                    // Verify beneficiary ownership
                    if (!beneficiary.getUser().getUserId().equals(userId)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                            ApiResponse.<TransactionResponse>builder()
                                .success(false)
                                .message("Access denied")
                                .errorDetails("You can only transfer to your own beneficiaries")
                                .errorCode("ACCESS_DENIED")
                                .path(httpRequest.getRequestURI())
                                .build()
                        );
                    }
                    
                    // Create payment to beneficiary
                    transaction = transactionService.createPayment(
                        fromAccount, 
                        amount, 
                        description, 
                        beneficiary.getBeneficiaryAccountNumber(), 
                        beneficiary.getBeneficiaryName(), 
                        beneficiary.getBankName(), 
                        currentUser
                    );
                    break;
                    
                case "ACCOUNT":
                    String toAccountNumber = (String) requestData.get("toAccountNumber");
                    if (toAccountNumber == null || toAccountNumber.trim().isEmpty()) {
                        return ResponseEntity.badRequest().body(
                            ApiResponse.<TransactionResponse>builder()
                                .success(false)
                                .message("Missing account number")
                                .errorDetails("toAccountNumber is required for account transfers")
                                .path(httpRequest.getRequestURI())
                                .build()
                        );
                    }
                    
                    // Get beneficiary name from request (required for external transfers)
                    String beneficiaryName = (String) requestData.get("beneficiaryName");
                    String bankName = (String) requestData.get("bankName");
                    String branchName = (String) requestData.get("branchName");
                    Boolean saveAsBeneficiary = (Boolean) requestData.get("saveAsBeneficiary");
                    
                    // Check if this is an internal account (same bank)
                    AccountResponse internalAccount = null;
                    try {
                        internalAccount = accountService.getAccountByNumber(toAccountNumber);
                    } catch (Exception e) {
                        // Account not found in our bank, treat as external
                    }
                    
                    if (internalAccount != null) {
                        // Internal transfer to another customer's account
                        Account targetAccount = accountService.getAccountEntityById(internalAccount.getAccountId());
                        transaction = transactionService.createTransfer(
                            fromAccount, targetAccount, amount, description + " (QuickTransfer)", currentUser
                        );
                        
                        // Save as beneficiary if requested
                        if (saveAsBeneficiary != null && saveAsBeneficiary) {
                            try {
                                AddBeneficiaryRequest beneficiaryRequest = new AddBeneficiaryRequest();
                                beneficiaryRequest.setBeneficiaryName(internalAccount.getAccountHolderName());
                                beneficiaryRequest.setBeneficiaryAccountNumber(toAccountNumber);
                                beneficiaryRequest.setBankName("Internal Bank");
                                beneficiaryRequest.setBranchName("Internal Branch");
                                beneficiaryRequest.setBeneficiaryType(com.bank.online_web_bank.enums.BeneficiaryType.INTERNAL);
                                beneficiaryRequest.setNotes("Added from QuickTransfer");
                                
                                beneficiaryService.addBeneficiary(beneficiaryRequest, currentUser);
                                log.info("Beneficiary added successfully for user: {}", currentUser.getEmail());
                            } catch (Exception be) {
                                log.warn("Failed to save as beneficiary: {}", be.getMessage());
                                // Don't fail the transfer if beneficiary save fails
                            }
                        }
                    } else {
                        // External transfer - create payment
                        transaction = transactionService.createPayment(
                            fromAccount, 
                            amount, 
                            description + " (QuickTransfer)", 
                            toAccountNumber, 
                            beneficiaryName != null ? beneficiaryName : "External Account Holder", 
                            bankName != null ? bankName : "External Bank", 
                            currentUser
                        );
                        
                        // Save as beneficiary if requested (external)
                        if (saveAsBeneficiary != null && saveAsBeneficiary && beneficiaryName != null) {
                            try {
                                AddBeneficiaryRequest beneficiaryRequest = new AddBeneficiaryRequest();
                                beneficiaryRequest.setBeneficiaryName(beneficiaryName);
                                beneficiaryRequest.setBeneficiaryAccountNumber(toAccountNumber);
                                beneficiaryRequest.setBankName(bankName != null ? bankName : "External Bank");
                                beneficiaryRequest.setBranchName(branchName != null ? branchName : "External Branch");
                                beneficiaryRequest.setBeneficiaryType(com.bank.online_web_bank.enums.BeneficiaryType.EXTERNAL);
                                beneficiaryRequest.setNotes("Added from QuickTransfer");
                                
                                beneficiaryService.addBeneficiary(beneficiaryRequest, currentUser);
                                log.info("External beneficiary added successfully for user: {}", currentUser.getEmail());
                            } catch (Exception be) {
                                log.warn("Failed to save external beneficiary: {}", be.getMessage());
                                // Don't fail the transfer if beneficiary save fails
                            }
                        }
                    }
                    break;
                    
                default:
                    return ResponseEntity.badRequest().body(
                        ApiResponse.<TransactionResponse>builder()
                            .success(false)
                            .message("Invalid transfer method")
                            .errorDetails("Supported methods: OWN_ACCOUNT, BENEFICIARY, ACCOUNT")
                            .path(httpRequest.getRequestURI())
                            .build()
                    );
            }
            
            return ResponseEntity.ok(
                ApiResponse.<TransactionResponse>builder()
                    .success(true)
                    .message("Money transfer completed successfully")
                    .data(transaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Money transfer failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Money transfer failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }

    /**
     * Search Internal Account by Account Number
     * GET /api/customer/accounts/search?accountNumber={accountNumber}
     */
    @GetMapping("/accounts/search")
    public ResponseEntity<ApiResponse<Map<String, Object>>> searchInternalAccount(
            @RequestParam String accountNumber,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            log.info("Internal account search by customer: {} for account: {}", userId, accountNumber);
            
            // Search for the account
            AccountResponse account = accountService.getAccountByNumber(accountNumber);
            
            if (account == null) {
                return ResponseEntity.ok(
                    ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("Account not found")
                        .errorDetails("This account number does not exist in our bank")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Check if it's the same customer's account
            if (account.getCustomerId().equals(userId)) {
                return ResponseEntity.ok(
                    ApiResponse.<Map<String, Object>>builder()
                        .success(false)
                        .message("Cannot transfer to your own account")
                        .errorDetails("Please use 'My Accounts' option for transfers between your own accounts")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Get the account holder details
            User accountHolder = userService.getUserEntityById(account.getCustomerId());
            
            Map<String, Object> accountInfo = new HashMap<>();
            accountInfo.put("accountNumber", account.getAccountNumber());
            accountInfo.put("accountType", account.getAccountType());
            accountInfo.put("holderName", accountHolder.getFirstName() + " " + accountHolder.getLastName());
            accountInfo.put("bankName", "Sri Lanka Commercial Bank"); // Your bank name
            accountInfo.put("branchName", "Main Branch"); // You can enhance this
            accountInfo.put("isInternal", true);
            accountInfo.put("transferCharge", 0.00); // No charge for internal transfers
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Account found")
                    .data(accountInfo)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Account search failed: {}", e.getMessage());
            
            // Return as external account if not found internally
            Map<String, Object> externalAccountInfo = new HashMap<>();
            externalAccountInfo.put("accountNumber", accountNumber);
            externalAccountInfo.put("accountType", "External");
            externalAccountInfo.put("holderName", "External Account Holder");
            externalAccountInfo.put("bankName", "External Bank");
            externalAccountInfo.put("branchName", "External Branch");
            externalAccountInfo.put("isInternal", false);
            externalAccountInfo.put("transferCharge", 25.00); // ₨25 charge for external transfers
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("External account")
                    .data(externalAccountInfo)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Search Internal Account by Account Number (Path Variable)
     * GET /api/customer/accounts/search/{accountNumber}
     */
    @GetMapping("/accounts/search/{accountNumber}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> searchInternalAccountByPath(
            @PathVariable String accountNumber,
            HttpServletRequest httpRequest,
            HttpSession session) {
        return searchInternalAccount(accountNumber, httpRequest, session);
    }

    /**
     * Get Transaction Receipt
     * GET /api/customer/transactions/{transactionId}/receipt
     */
    @GetMapping("/transactions/{transactionId}/receipt")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionReceipt(
            @PathVariable Long transactionId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            TransactionResponse transaction = transactionService.getTransactionById(transactionId);
            
            // Verify customer can access this transaction
            if (!transactionService.canUserAccessTransaction(transactionId, 
                    userService.getUserEntityById(userId))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<TransactionResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only access your own transactions")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            return ResponseEntity.ok(
                ApiResponse.<TransactionResponse>builder()
                    .success(true)
                    .message("Transaction receipt retrieved successfully")
                    .data(transaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get transaction receipt failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Failed to retrieve transaction receipt")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== BENEFICIARY MANAGEMENT ==========
    
    /**
     * Get Beneficiaries
     * GET /api/customer/beneficiaries
     */
    @GetMapping("/beneficiaries")
    public ResponseEntity<ApiResponse<List<BeneficiaryResponse>>> getBeneficiaries(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            List<BeneficiaryResponse> beneficiaries = beneficiaryService.getUserBeneficiaries(currentUser);
            
            return ResponseEntity.ok(
                ApiResponse.<List<BeneficiaryResponse>>builder()
                    .success(true)
                    .message("Beneficiaries retrieved successfully")
                    .data(beneficiaries)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get beneficiaries failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<BeneficiaryResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve beneficiaries")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Add Beneficiary
     * POST /api/customer/beneficiaries
     */
    @PostMapping("/beneficiaries")
    public ResponseEntity<ApiResponse<BeneficiaryResponse>> addBeneficiary(
            @Valid @RequestBody AddBeneficiaryRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            log.info("Add beneficiary attempt by customer: {} for account: {}", 
                userId, request.getBeneficiaryAccountNumber());
            
            BeneficiaryResponse beneficiary = beneficiaryService.addBeneficiary(request, currentUser);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<BeneficiaryResponse>builder()
                    .success(true)
                    .message("Beneficiary added successfully")
                    .data(beneficiary)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Add beneficiary failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<BeneficiaryResponse>builder()
                    .success(false)
                    .message("Failed to add beneficiary")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update Beneficiary
     * PUT /api/customer/beneficiaries/{beneficiaryId}
     */
    @PutMapping("/beneficiaries/{beneficiaryId}")
    public ResponseEntity<ApiResponse<BeneficiaryResponse>> updateBeneficiary(
            @PathVariable Long beneficiaryId,
            @Valid @RequestBody UpdateBeneficiaryRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            BeneficiaryResponse updatedBeneficiary = beneficiaryService.updateBeneficiary(
                beneficiaryId, request, currentUser);
            
            return ResponseEntity.ok(
                ApiResponse.<BeneficiaryResponse>builder()
                    .success(true)
                    .message("Beneficiary updated successfully")
                    .data(updatedBeneficiary)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Update beneficiary failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<BeneficiaryResponse>builder()
                    .success(false)
                    .message("Failed to update beneficiary")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Delete Beneficiary
     * DELETE /api/customer/beneficiaries/{beneficiaryId}
     */
    @DeleteMapping("/beneficiaries/{beneficiaryId}")
    public ResponseEntity<ApiResponse<String>> deleteBeneficiary(
            @PathVariable Long beneficiaryId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            beneficiaryService.deleteBeneficiary(beneficiaryId, currentUser);
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("Beneficiary deleted successfully")
                    .data("Beneficiary removed from your list")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Delete beneficiary failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Failed to delete beneficiary")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * QuickTransfer with option to save as beneficiary
     * POST /api/customer/quick-transfer
     */
    @PostMapping("/quick-transfer")
    public ResponseEntity<ApiResponse<Map<String, Object>>> quickTransfer(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            String accountNumber = (String) request.get("accountNumber");
            String beneficiaryName = (String) request.get("beneficiaryName");
            String bankName = (String) request.get("bankName");
            Boolean saveAsBeneficiary = (Boolean) request.get("saveAsBeneficiary");
            
            log.info("QuickTransfer request by customer: {} for account: {}", userId, accountNumber);
            
            Map<String, Object> response = new HashMap<>();
            
            // Search for internal account first
            try {
                AccountResponse account = accountService.getAccountByNumber(accountNumber);
                
                if (account != null && !account.getCustomerId().equals(userId)) {
                    // Internal account found
                    User accountHolder = userService.getUserEntityById(account.getCustomerId());
                    
                    response.put("accountNumber", account.getAccountNumber());
                    response.put("accountType", account.getAccountType());
                    response.put("holderName", accountHolder.getFirstName() + " " + accountHolder.getLastName());
                    response.put("bankName", "Sri Lanka Commercial Bank");
                    response.put("branchName", "Main Branch");
                    response.put("isInternal", true);
                    response.put("transferCharge", 0.00);
                    response.put("processingTime", "Instant");
                    
                    // If user wants to save as beneficiary for internal account
                    if (saveAsBeneficiary != null && saveAsBeneficiary) {
                        try {
                            AddBeneficiaryRequest beneficiaryRequest = new AddBeneficiaryRequest();
                            beneficiaryRequest.setBeneficiaryName(accountHolder.getFirstName() + " " + accountHolder.getLastName());
                            beneficiaryRequest.setBeneficiaryAccountNumber(account.getAccountNumber());
                            beneficiaryRequest.setBankName("Sri Lanka Commercial Bank");
                            beneficiaryRequest.setBranchName("Main Branch");
                            beneficiaryRequest.setNickname(accountHolder.getFirstName() + "'s Account");
                            
                            BeneficiaryResponse savedBeneficiary = beneficiaryService.addBeneficiary(beneficiaryRequest, currentUser);
                            response.put("savedAsBeneficiary", true);
                            response.put("beneficiaryId", savedBeneficiary.getBeneficiaryId());
                        } catch (Exception e) {
                            log.warn("Failed to save as beneficiary: {}", e.getMessage());
                            response.put("savedAsBeneficiary", false);
                            response.put("beneficiaryError", e.getMessage());
                        }
                    }
                    
                } else {
                    // External account
                    response.put("accountNumber", accountNumber);
                    response.put("accountType", "External");
                    response.put("holderName", beneficiaryName != null ? beneficiaryName : "External Account Holder");
                    response.put("bankName", bankName != null ? bankName : "External Bank");
                    response.put("branchName", "External Branch");
                    response.put("isInternal", false);
                    response.put("transferCharge", 25.00);
                    response.put("processingTime", "1-2 Business Days");
                    
                    // If user wants to save as beneficiary for external account
                    if (saveAsBeneficiary != null && saveAsBeneficiary) {
                        try {
                            AddBeneficiaryRequest beneficiaryRequest = new AddBeneficiaryRequest();
                            beneficiaryRequest.setBeneficiaryName(beneficiaryName != null ? beneficiaryName : "External Account");
                            beneficiaryRequest.setBeneficiaryAccountNumber(accountNumber);
                            beneficiaryRequest.setBankName(bankName != null ? bankName : "External Bank");
                            beneficiaryRequest.setBranchName("External Branch");
                            beneficiaryRequest.setNickname(beneficiaryName != null ? beneficiaryName : "External Account");
                            
                            BeneficiaryResponse savedBeneficiary = beneficiaryService.addBeneficiary(beneficiaryRequest, currentUser);
                            response.put("savedAsBeneficiary", true);
                            response.put("beneficiaryId", savedBeneficiary.getBeneficiaryId());
                        } catch (Exception e) {
                            log.warn("Failed to save as beneficiary: {}", e.getMessage());
                            response.put("savedAsBeneficiary", false);
                            response.put("beneficiaryError", e.getMessage());
                        }
                    }
                }
                
            } catch (Exception e) {
                // Treat as external account
                response.put("accountNumber", accountNumber);
                response.put("accountType", "External");
                response.put("holderName", beneficiaryName != null ? beneficiaryName : "External Account Holder");
                response.put("bankName", bankName != null ? bankName : "External Bank");
                response.put("branchName", "External Branch");
                response.put("isInternal", false);
                response.put("transferCharge", 25.00);
                response.put("processingTime", "1-2 Business Days");
                
                // Save as beneficiary for external account
                if (saveAsBeneficiary != null && saveAsBeneficiary) {
                    try {
                        AddBeneficiaryRequest beneficiaryRequest = new AddBeneficiaryRequest();
                        beneficiaryRequest.setBeneficiaryName(beneficiaryName != null ? beneficiaryName : "External Account");
                        beneficiaryRequest.setBeneficiaryAccountNumber(accountNumber);
                        beneficiaryRequest.setBankName(bankName != null ? bankName : "External Bank");
                        beneficiaryRequest.setBranchName("External Branch");
                        beneficiaryRequest.setNickname(beneficiaryName != null ? beneficiaryName : "External Account");
                        
                        BeneficiaryResponse savedBeneficiary = beneficiaryService.addBeneficiary(beneficiaryRequest, currentUser);
                        response.put("savedAsBeneficiary", true);
                        response.put("beneficiaryId", savedBeneficiary.getBeneficiaryId());
                    } catch (Exception ex) {
                        log.warn("Failed to save as beneficiary: {}", ex.getMessage());
                        response.put("savedAsBeneficiary", false);
                        response.put("beneficiaryError", ex.getMessage());
                    }
                }
            }
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Account details retrieved successfully")
                    .data(response)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("QuickTransfer failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to process quick transfer request")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== LOAN OPERATIONS ==========
    
    /**
     * Browse Available Loan Products
     * GET /api/customer/loan-products
     */
    @GetMapping("/loan-products")
    public ResponseEntity<ApiResponse<List<LoanProductResponse>>> browseLoanProducts(
            @RequestParam(required = false) LoanType loanType,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            // No authentication required for browsing products
            List<LoanProductResponse> loanProducts;
            
            if (loanType != null) {
                loanProducts = loanProductService.getActiveLoanProductsByType(loanType);
            } else {
                loanProducts = loanProductService.getActiveLoanProducts();
            }
            
            return ResponseEntity.ok(
                ApiResponse.<List<LoanProductResponse>>builder()
                    .success(true)
                    .message("Loan products retrieved successfully")
                    .data(loanProducts)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Browse loan products failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<LoanProductResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve loan products")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Customer Loans
     * GET /api/customer/loans
     */
    @GetMapping("/loans")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getLoans(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            List<LoanResponse> loans = loanService.getCustomerLoans(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(true)
                    .message("Loans retrieved successfully")
                    .data(loans)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loans failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve loans")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Apply for Loan
     * POST /api/customer/loans/apply
     */
    @PostMapping("/loans/apply")
    public ResponseEntity<ApiResponse<LoanResponse>> applyForLoan(
            @Valid @RequestBody LoanApplicationRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            log.info("Loan application by customer: {} for amount: {}", 
                userId, request.getLoanAmount());
            
            LoanResponse loanApplication = loanService.applyForLoan(request, currentUser);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("Loan application submitted successfully")
                    .data(loanApplication)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Loan application failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("Loan application failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Loan Details
     * GET /api/customer/loans/{loanId}
     */
    @GetMapping("/loans/{loanId}")
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanDetails(
            @PathVariable Long loanId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            LoanResponse loan = loanService.getLoanById(loanId);
            
            // Verify loan ownership
            if (!loan.getCustomerId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<LoanResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only access your own loans")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            return ResponseEntity.ok(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("Loan details retrieved successfully")
                    .data(loan)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loan details failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("Failed to retrieve loan details")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Make Loan Payment
     * POST /api/customer/loans/{loanId}/payments
     */
    @PostMapping("/loans/{loanId}/payments")
    public ResponseEntity<ApiResponse<TransactionResponse>> makeLoanPayment(
            @PathVariable Long loanId,
            @RequestParam BigDecimal amount,
            @RequestParam Long fromAccountId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            // Verify account ownership
            Account fromAccount = accountService.getAccountEntityById(fromAccountId);
            if (!fromAccount.getUser().getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<TransactionResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only use your own accounts for payments")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            log.info("Loan payment by customer: {} for loan: {} amount: {}", 
                userId, loanId, amount);
            
            TransactionResponse paymentTransaction = transactionService.createLoanPayment(
                fromAccount, loanId, amount, currentUser);
            
            return ResponseEntity.ok(
                ApiResponse.<TransactionResponse>builder()
                    .success(true)
                    .message("Loan payment completed successfully")
                    .data(paymentTransaction)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Loan payment failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Loan payment failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Cancel Loan Application
     * PUT /api/customer/loans/{loanId}/cancel
     */
    @PutMapping("/loans/{loanId}/cancel")
    public ResponseEntity<ApiResponse<LoanResponse>> cancelLoanApplication(
            @PathVariable Long loanId,
            @RequestParam(required = false) String cancellationReason,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            log.info("Loan cancellation request by customer: {} for loan: {}", userId, loanId);
            
            // Get loan details first
            LoanResponse loan = loanService.getLoanById(loanId);
            
            // Verify loan ownership
            if (!loan.getCustomerId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<LoanResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only cancel your own loan applications")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Check if loan can be cancelled (only PENDING or UNDER_REVIEW loans can be cancelled)
            if (!LoanStatus.PENDING.equals(loan.getStatus()) && !LoanStatus.UNDER_REVIEW.equals(loan.getStatus())) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<LoanResponse>builder()
                        .success(false)
                        .message("Cannot cancel loan")
                        .errorDetails("Only pending or under-review loan applications can be cancelled. Current status: " + loan.getStatus())
                        .errorCode("INVALID_LOAN_STATUS")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Cancel the loan
            String reason = cancellationReason != null ? cancellationReason : "Cancelled by customer";
            LoanResponse cancelledLoan = loanService.cancelLoanApplication(loanId, reason, currentUser);
            
            return ResponseEntity.ok(
                ApiResponse.<LoanResponse>builder()
                    .success(true)
                    .message("Loan application cancelled successfully")
                    .data(cancelledLoan)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Loan cancellation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<LoanResponse>builder()
                    .success(false)
                    .message("Failed to cancel loan application")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Loans by Status
     * GET /api/customer/loans/status/{status}
     */
    @GetMapping("/loans/status/{status}")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getLoansByStatus(
            @PathVariable String status,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            // Validate status
            try {
                LoanStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<List<LoanResponse>>builder()
                        .success(false)
                        .message("Invalid loan status")
                        .errorDetails("Valid statuses: PENDING, UNDER_REVIEW, APPROVED, REJECTED, ACTIVE, COMPLETED, DEFAULTED, CLOSED, ON_HOLD")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            List<LoanResponse> loans = loanService.getCustomerLoansByStatus(userId, LoanStatus.valueOf(status.toUpperCase()));
            
            return ResponseEntity.ok(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(true)
                    .message("Loans retrieved successfully")
                    .data(loans)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loans by status failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<LoanResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve loans")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Loan Application Summary
     * GET /api/customer/loans/summary
     */
    @GetMapping("/loans/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLoanSummary(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            List<LoanResponse> allLoans = loanService.getCustomerLoans(userId);
            
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalApplications", allLoans.size());
            summary.put("pendingApplications", allLoans.stream().filter(l -> LoanStatus.PENDING.equals(l.getStatus())).count());
            summary.put("underReviewApplications", allLoans.stream().filter(l -> LoanStatus.UNDER_REVIEW.equals(l.getStatus())).count());
            summary.put("approvedApplications", allLoans.stream().filter(l -> LoanStatus.APPROVED.equals(l.getStatus())).count());
            summary.put("rejectedApplications", allLoans.stream().filter(l -> LoanStatus.REJECTED.equals(l.getStatus())).count());
            summary.put("activeLoans", allLoans.stream().filter(l -> LoanStatus.ACTIVE.equals(l.getStatus())).count());
            summary.put("completedLoans", allLoans.stream().filter(l -> LoanStatus.COMPLETED.equals(l.getStatus())).count());
            
            // Calculate total loan amount for active loans
            BigDecimal totalActiveLoanAmount = allLoans.stream()
                .filter(l -> LoanStatus.ACTIVE.equals(l.getStatus()))
                .map(l -> l.getPrincipalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            summary.put("totalActiveLoanAmount", totalActiveLoanAmount);
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Loan summary retrieved successfully")
                    .data(summary)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get loan summary failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve loan summary")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== KYC DOCUMENT MANAGEMENT ==========
    
    /**
     * Upload KYC Document
     * POST /api/customer/kyc/documents
     */
    @PostMapping("/kyc/documents")
    public ResponseEntity<ApiResponse<KYCDocumentResponse>> uploadKYCDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") String documentType,
            @RequestParam(value = "description", required = false) String description,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            log.info("KYC document upload by customer: {} type: {}", userId, documentType);
            
            com.bank.online_web_bank.entity.KYCDocument document = kycDocumentService.uploadDocument(
                currentUser, DocumentType.valueOf(documentType.toUpperCase()), 
                file, description);
            
            // Convert to response DTO
            KYCDocumentResponse documentResponse = com.bank.online_web_bank.mapper.KYCDocumentMapper.toResponse(document);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<KYCDocumentResponse>builder()
                    .success(true)
                    .message("KYC document uploaded successfully")
                    .data(documentResponse)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("KYC document upload failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<KYCDocumentResponse>builder()
                    .success(false)
                    .message("KYC document upload failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get KYC Documents
     * GET /api/customer/kyc/documents
     */
    @GetMapping("/kyc/documents")
    public ResponseEntity<ApiResponse<List<KYCDocumentResponse>>> getKYCDocuments(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            java.util.List<com.bank.online_web_bank.entity.KYCDocument> documents = kycDocumentService.getUserDocuments(currentUser);
            
            // Convert to response DTOs
            List<KYCDocumentResponse> documentResponses = documents.stream()
                .map(com.bank.online_web_bank.mapper.KYCDocumentMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
            
            return ResponseEntity.ok(
                ApiResponse.<List<KYCDocumentResponse>>builder()
                    .success(true)
                    .message("KYC documents retrieved successfully")
                    .data(documentResponses)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get KYC documents failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<KYCDocumentResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve KYC documents")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get KYC Status
     * GET /api/customer/kyc/status
     */
    @GetMapping("/kyc/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getKYCStatus(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            Map<String, Object> kycStatus = kycDocumentService.getKYCCompletionStatus(currentUser);
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("KYC status retrieved successfully")
                    .data(kycStatus)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get KYC status failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve KYC status")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update KYC Document
     * PUT /api/customer/kyc/documents/{documentId}
     */
    @PutMapping("/kyc/documents/{documentId}")
    public ResponseEntity<ApiResponse<KYCDocumentResponse>> updateKYCDocument(
            @PathVariable Long documentId,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "documentType", required = false) String documentType,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            log.info("KYC document update by customer: {} documentId: {}", userId, documentId);
            
            // Get existing document
            KYCDocument existingDocument = kycDocumentService.getDocumentById(documentId);
            
            // Verify ownership
            if (!existingDocument.getUser().getUserId().equals(userId)) {
                throw new ValidationException("You don't have permission to update this document");
            }
            
            KYCDocument updatedDocument;
            
            // Replace file if provided
            if (file != null && !file.isEmpty()) {
                updatedDocument = kycDocumentService.replaceDocument(documentId, file, currentUser);
            } else {
                updatedDocument = existingDocument;
            }
            
            // Update document type if provided
            if (documentType != null && !documentType.isEmpty()) {
                updatedDocument.setDocumentType(DocumentType.valueOf(documentType.toUpperCase()));
                updatedDocument.setStatus(DocumentStatus.PENDING); // Reset to pending when type changes
                updatedDocument.setUpdatedAt(java.time.LocalDateTime.now());
                // Save the changes
                updatedDocument = kycDocumentService.updateDocument(updatedDocument);
            }
            
            // Convert to response DTO
            KYCDocumentResponse documentResponse = com.bank.online_web_bank.mapper.KYCDocumentMapper.toResponse(updatedDocument);
            
            return ResponseEntity.ok(
                ApiResponse.<KYCDocumentResponse>builder()
                    .success(true)
                    .message("KYC document updated successfully")
                    .data(documentResponse)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("KYC document update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<KYCDocumentResponse>builder()
                    .success(false)
                    .message("KYC document update failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Delete KYC Document
     * DELETE /api/customer/kyc/documents/{documentId}
     */
    @DeleteMapping("/kyc/documents/{documentId}")
    public ResponseEntity<ApiResponse<Void>> deleteKYCDocument(
            @PathVariable Long documentId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            log.info("KYC document deletion by customer: {} documentId: {}", userId, documentId);
            
            // Get existing document
            KYCDocument existingDocument = kycDocumentService.getDocumentById(documentId);
            
            // Verify ownership
            if (!existingDocument.getUser().getUserId().equals(userId)) {
                throw new ValidationException("You don't have permission to delete this document");
            }
            
            // Delete document
            kycDocumentService.deleteDocument(documentId, "Deleted by customer", currentUser);
            
            return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                    .success(true)
                    .message("KYC document deleted successfully")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("KYC document deletion failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Void>builder()
                    .success(false)
                    .message("KYC document deletion failed")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== SUPPORT OPERATIONS ==========
    
    /**
     * Create Support Ticket
     * POST /api/customer/support/tickets
     */
    @PostMapping("/support/tickets")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> createSupportTicket(
            @Valid @RequestBody CreateSupportTicketRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            log.info("Support ticket creation by customer: {} subject: {}", 
                userId, request.getSubject());
            
            com.bank.online_web_bank.entity.SupportTicket ticket = supportTicketService.createTicket(
                request.getTicketType(),
                request.getPriority(),
                request.getSubject(),
                request.getDescription(),
                currentUser
            );
            
            // Convert to response DTO
            SupportTicketResponse ticketResponse = com.bank.online_web_bank.mapper.SupportTicketMapper.toCustomerResponse(ticket);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<SupportTicketResponse>builder()
                    .success(true)
                    .message("Support ticket created successfully")
                    .data(ticketResponse)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Create support ticket failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<SupportTicketResponse>builder()
                    .success(false)
                    .message("Failed to create support ticket")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Customer Support Tickets
     * GET /api/customer/support/tickets
     */
    @GetMapping("/support/tickets")
    public ResponseEntity<ApiResponse<List<SupportTicketResponse>>> getSupportTickets(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            org.springframework.data.domain.Pageable pageable = PageRequest.of(0, 100); // Get all tickets
            org.springframework.data.domain.Page<com.bank.online_web_bank.entity.SupportTicket> ticketPage = 
                supportTicketService.getCustomerTickets(currentUser, pageable);
            
            // Convert to response DTOs
            List<SupportTicketResponse> tickets = ticketPage.getContent().stream()
                .map(com.bank.online_web_bank.mapper.SupportTicketMapper::toCustomerResponse)
                .collect(java.util.stream.Collectors.toList());
            
            return ResponseEntity.ok(
                ApiResponse.<List<SupportTicketResponse>>builder()
                    .success(true)
                    .message("Support tickets retrieved successfully")
                    .data(tickets)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get support tickets failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<List<SupportTicketResponse>>builder()
                    .success(false)
                    .message("Failed to retrieve support tickets")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Get Support Ticket Details
     * GET /api/customer/support/tickets/{ticketId}
     */
    @GetMapping("/support/tickets/{ticketId}")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> getSupportTicketDetails(
            @PathVariable Long ticketId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            com.bank.online_web_bank.entity.SupportTicket ticket = supportTicketService.getTicketById(ticketId);
            
            // Verify ticket ownership
            if (!ticket.getCustomer().getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<SupportTicketResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only access your own support tickets")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Convert to response DTO
            SupportTicketResponse ticketResponse = com.bank.online_web_bank.mapper.SupportTicketMapper.toCustomerResponse(ticket);
            
            return ResponseEntity.ok(
                ApiResponse.<SupportTicketResponse>builder()
                    .success(true)
                    .message("Support ticket details retrieved successfully")
                    .data(ticketResponse)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get support ticket details failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<SupportTicketResponse>builder()
                    .success(false)
                    .message("Failed to retrieve support ticket details")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Update Support Ticket (Customer can only edit OPEN tickets)
     * PUT /api/customer/support/tickets/{ticketId}
     */
    @PutMapping("/support/tickets/{ticketId}")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> updateSupportTicket(
            @PathVariable Long ticketId,
            @Valid @RequestBody CreateSupportTicketRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            com.bank.online_web_bank.entity.SupportTicket ticket = supportTicketService.getTicketById(ticketId);
            
            // Verify ticket ownership
            if (!ticket.getCustomer().getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<SupportTicketResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only update your own support tickets")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Only allow editing OPEN tickets
            if (ticket.getStatus() != com.bank.online_web_bank.enums.TicketStatus.OPEN) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<SupportTicketResponse>builder()
                        .success(false)
                        .message("Cannot edit ticket")
                        .errorDetails("Only OPEN tickets can be edited. Current status: " + ticket.getStatus())
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            log.info("Customer {} updating ticket {}", userId, ticketId);
            
            // Use the service's update method with type support
            User customer = ticket.getCustomer();
            com.bank.online_web_bank.entity.SupportTicket updatedTicket = supportTicketService.updateTicket(
                ticketId,
                request.getSubject(),
                request.getDescription(),
                request.getPriority(),
                request.getTicketType(),
                customer
            );
            
            SupportTicketResponse ticketResponse = com.bank.online_web_bank.mapper.SupportTicketMapper.toCustomerResponse(updatedTicket);
            
            return ResponseEntity.ok(
                ApiResponse.<SupportTicketResponse>builder()
                    .success(true)
                    .message("Support ticket updated successfully")
                    .data(ticketResponse)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Update support ticket failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<SupportTicketResponse>builder()
                    .success(false)
                    .message("Failed to update support ticket")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    /**
     * Delete Support Ticket (Customer can only delete OPEN tickets)
     * DELETE /api/customer/support/tickets/{ticketId}
     */
    @DeleteMapping("/support/tickets/{ticketId}")
    public ResponseEntity<ApiResponse<String>> deleteSupportTicket(
            @PathVariable Long ticketId,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            
            com.bank.online_web_bank.entity.SupportTicket ticket = supportTicketService.getTicketById(ticketId);
            
            // Verify ticket ownership
            if (!ticket.getCustomer().getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only delete your own support tickets")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            // Only allow deleting OPEN tickets
            if (ticket.getStatus() != com.bank.online_web_bank.enums.TicketStatus.OPEN) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.<String>builder()
                        .success(false)
                        .message("Cannot delete ticket")
                        .errorDetails("Only OPEN tickets can be deleted. Current status: " + ticket.getStatus())
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            log.info("Customer {} deleting ticket {}", userId, ticketId);
            
            supportTicketService.deleteTicket(ticketId);
            
            return ResponseEntity.ok(
                ApiResponse.<String>builder()
                    .success(true)
                    .message("Support ticket deleted successfully")
                    .data("Ticket " + ticket.getTicketNumber() + " has been deleted")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Delete support ticket failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<String>builder()
                    .success(false)
                    .message("Failed to delete support ticket")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== DASHBOARD & SUMMARY ==========
    
    /**
     * Get Customer Dashboard Summary
     * GET /api/customer/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardSummary(
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            Map<String, Object> dashboardData = new HashMap<>();
            
            // Account summary
            List<AccountResponse> accounts = accountService.getCustomerAccounts(userId);
            BigDecimal totalBalance = accounts.stream()
                .map(AccountResponse::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            dashboardData.put("totalAccounts", accounts.size());
            dashboardData.put("totalBalance", totalBalance);
            dashboardData.put("accounts", accounts);
            
            // Recent transactions (last 5)
            Pageable recentTransactions = PageRequest.of(0, 5);
            Page<TransactionResponse> recentTxns = transactionService.getUserTransactions(userId, recentTransactions);
            dashboardData.put("recentTransactions", recentTxns.getContent());
            
            // Loan summary
            List<LoanResponse> loans = loanService.getCustomerLoans(userId);
            BigDecimal totalLoanAmount = loans.stream()
                .map(LoanResponse::getRemainingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            dashboardData.put("totalLoans", loans.size());
            dashboardData.put("totalLoanAmount", totalLoanAmount);
            
            // KYC status
            Map<String, Object> kycStatus = kycDocumentService.getKYCCompletionStatus(currentUser);
            dashboardData.put("kycStatus", kycStatus);
            
            // Support tickets summary - get open tickets count
            org.springframework.data.domain.Pageable ticketPageable = PageRequest.of(0, 100);
            org.springframework.data.domain.Page<com.bank.online_web_bank.entity.SupportTicket> ticketPage = 
                supportTicketService.getCustomerTickets(currentUser, ticketPageable);
            
            long openTicketCount = ticketPage.getContent().stream()
                .filter(com.bank.online_web_bank.entity.SupportTicket::isOpen)
                .count();
            
            dashboardData.put("openTickets", openTicketCount);
            
            return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Dashboard summary retrieved successfully")
                    .data(dashboardData)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
            
        } catch (Exception e) {
            log.error("Get dashboard summary failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to retrieve dashboard summary")
                    .errorDetails(e.getMessage())
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }

    /**
     * Validate Internal Account Number
     * GET /api/customer/accounts/validate/{accountNumber}
     */
    @GetMapping("/accounts/validate/{accountNumber}")
    public ResponseEntity<ApiResponse<BeneficiaryService.InternalAccountDetails>> validateInternalAccount(
            @PathVariable String accountNumber,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            validateCustomerSession(session);
            
            BeneficiaryService.InternalAccountDetails accountDetails = beneficiaryService.validateInternalAccount(accountNumber);
            
            if (accountDetails != null) {
                return ResponseEntity.ok(
                    ApiResponse.<BeneficiaryService.InternalAccountDetails>builder()
                        .success(true)
                        .message("Internal account found")
                        .data(accountDetails)
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            } else {
                return ResponseEntity.ok(
                    ApiResponse.<BeneficiaryService.InternalAccountDetails>builder()
                        .success(false)
                        .message("Account not found or invalid")
                        .data(null)
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
        } catch (Exception e) {
            log.error("Internal account validation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<BeneficiaryService.InternalAccountDetails>builder()
                    .success(false)
                    .message("Validation failed: " + e.getMessage())
                    .data(null)
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Validate customer session and return user ID
     */
    private Long validateCustomerSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        UserRole userRole = (UserRole) session.getAttribute("userRole");
        
        if (userId == null || userRole == null) {
            throw new SecurityException("Authentication required");
        }
        
        if (userRole != UserRole.CUSTOMER) {
            throw new SecurityException("Customer access only");
        }
        
        return userId;
    }
    
    /**
     * Unified Transfer Money - Handles all transfer types
     * POST /api/customer/transfer
     */
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> unifiedTransfer(
            @RequestBody Map<String, Object> requestData,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            // Extract common transfer data
            String transferMethod = (String) requestData.get("transferMethod");
            Long fromAccountId = Long.valueOf(requestData.get("fromAccountId").toString());
            BigDecimal amount = new BigDecimal(requestData.get("amount").toString());
            String description = (String) requestData.get("description");
            
            log.info("Unified transfer attempt by customer: {} for amount: {} using method: {}", 
                userId, amount, transferMethod);
            
            // Get the source account
            Account fromAccount = accountService.getAccountEntityById(fromAccountId);
            
            // Verify account ownership
            if (!fromAccount.getUser().getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<TransactionResponse>builder()
                        .success(false)
                        .message("Access denied")
                        .errorDetails("You can only transfer from your own accounts")
                        .errorCode("ACCESS_DENIED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
            TransactionResponse transaction = null;
            
            // Handle different transfer methods
            switch (transferMethod) {
                case "own-account":
                    // Own account transfer (FREE)
                    Long toAccountId = Long.valueOf(requestData.get("toAccountId").toString());
                    Account toAccount = accountService.getAccountEntityById(toAccountId);
                    
                    // Verify destination account ownership
                    if (!toAccount.getUser().getUserId().equals(userId)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                            ApiResponse.<TransactionResponse>builder()
                                .success(false)
                                .message("Access denied")
                                .errorDetails("You can only transfer to your own accounts")
                                .errorCode("ACCESS_DENIED")
                                .path(httpRequest.getRequestURI())
                                .build()
                        );
                    }
                    
                    // Use existing createTransfer method for own accounts
                    transaction = transactionService.createTransfer(
                        fromAccount, toAccount, amount, description, currentUser
                    );
                    break;
                    
                case "beneficiary":
                    // Beneficiary transfer (0.1% fee) - Create external transfer
                    Long beneficiaryId = Long.valueOf(requestData.get("beneficiaryId").toString());
                    
                    // Get beneficiary details
                    com.bank.online_web_bank.entity.Beneficiary beneficiary = beneficiaryService.getBeneficiaryEntityById(beneficiaryId);
                    if (!beneficiary.getUser().getUserId().equals(userId)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                            ApiResponse.<TransactionResponse>builder()
                                .success(false)
                                .message("Access denied")
                                .errorDetails("You can only transfer to your own beneficiaries")
                                .errorCode("ACCESS_DENIED")
                                .path(httpRequest.getRequestURI())
                                .build()
                        );
                    }
                    
                    // Create external transfer to beneficiary
                    transaction = createBeneficiaryTransfer(fromAccount, beneficiary, amount, description, currentUser);
                    break;
                    
                case "quick-transfer":
                    // QuickTransfer (₨25.00 fee)
                    String toAccountNumber = (String) requestData.get("toAccountNumber");
                    String toAccountHolderName = (String) requestData.get("toAccountHolderName");
                    String bankName = (String) requestData.get("bankName");
                    String branchName = (String) requestData.get("branchName");
                    Boolean saveAsBeneficiary = (Boolean) requestData.get("saveAsBeneficiary");
                    
                    // Create external transfer for QuickTransfer
                    transaction = createExternalTransfer(fromAccount, toAccountNumber, toAccountHolderName, 
                        bankName, branchName, amount, description, currentUser);
                    
                    // Save as beneficiary if requested
                    if (saveAsBeneficiary != null && saveAsBeneficiary) {
                        try {
                            AddBeneficiaryRequest beneficiaryRequest = new AddBeneficiaryRequest();
                            beneficiaryRequest.setBeneficiaryName(toAccountHolderName);
                            beneficiaryRequest.setBeneficiaryAccountNumber(toAccountNumber);
                            beneficiaryRequest.setBankName(bankName != null ? bankName : "External Bank");
                            beneficiaryRequest.setBranchName(branchName != null ? branchName : "Main Branch");
                            beneficiaryRequest.setBeneficiaryType(com.bank.online_web_bank.enums.BeneficiaryType.EXTERNAL);
                            
                            beneficiaryService.addBeneficiary(beneficiaryRequest, currentUser);
                            log.info("Successfully saved QuickTransfer recipient as beneficiary for user: {}", userId);
                        } catch (Exception e) {
                            log.warn("Failed to save QuickTransfer recipient as beneficiary: {}", e.getMessage());
                            // Don't fail the transfer if beneficiary saving fails
                        }
                    }
                    break;
                    
                default:
                    return ResponseEntity.badRequest().body(
                        ApiResponse.<TransactionResponse>builder()
                            .success(false)
                            .message("Invalid transfer method")
                            .errorDetails("Supported methods: own-account, beneficiary, quick-transfer")
                            .errorCode("INVALID_TRANSFER_METHOD")
                            .path(httpRequest.getRequestURI())
                            .build()
                    );
            }
            
            if (transaction != null) {
                log.info("Transfer successful - Transaction ID: {} for customer: {}", 
                    transaction.getTransactionReference(), userId);
                
                return ResponseEntity.ok(
                    ApiResponse.<TransactionResponse>builder()
                        .success(true)
                        .message("Transfer completed successfully")
                        .data(transaction)
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    ApiResponse.<TransactionResponse>builder()
                        .success(false)
                        .message("Transfer failed")
                        .errorDetails("Unable to process the transfer at this time")
                        .errorCode("TRANSFER_FAILED")
                        .path(httpRequest.getRequestURI())
                        .build()
                );
            }
            
        } catch (IllegalArgumentException e) {
            log.error("Transfer validation error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Transfer validation failed")
                    .errorDetails(e.getMessage())
                    .errorCode("VALIDATION_ERROR")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        } catch (Exception e) {
            log.error("Transfer processing error: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse.<TransactionResponse>builder()
                    .success(false)
                    .message("Transfer failed")
                    .errorDetails("An unexpected error occurred during transfer processing")
                    .errorCode("INTERNAL_ERROR")
                    .path(httpRequest.getRequestURI())
                    .build()
            );
        }
    }

    /**
     * Helper method to create beneficiary transfer
     */
    private TransactionResponse createBeneficiaryTransfer(Account fromAccount, 
                                                         com.bank.online_web_bank.entity.Beneficiary beneficiary,
                                                         BigDecimal amount, String description, User user) {
        // Create TransferMoneyRequest for beneficiary transfer
        com.bank.online_web_bank.dto.request.TransferMoneyRequest request = 
            new com.bank.online_web_bank.dto.request.TransferMoneyRequest();
        request.setFromAccountId(fromAccount.getAccountId());
        request.setAmount(amount);
        request.setDescription(description != null ? description : "Beneficiary Transfer");
        request.setExternalAccountNumber(beneficiary.getBeneficiaryAccountNumber());
        request.setBeneficiaryName(beneficiary.getBeneficiaryName());
        request.setExternalBankName(beneficiary.getBankName());
        request.setTransferType("EXTERNAL");
        
        return transactionService.createTransfer(request, user);
    }
    
    /**
     * Helper method to create external transfer (QuickTransfer)
     */
    private TransactionResponse createExternalTransfer(Account fromAccount, String toAccountNumber,
                                                      String toAccountHolderName, String bankName, 
                                                      String branchName, BigDecimal amount, 
                                                      String description, User user) {
        // Create TransferMoneyRequest for QuickTransfer
        com.bank.online_web_bank.dto.request.TransferMoneyRequest request = 
            new com.bank.online_web_bank.dto.request.TransferMoneyRequest();
        request.setFromAccountId(fromAccount.getAccountId());
        request.setAmount(amount);
        request.setDescription(description != null ? description : "QuickTransfer");
        request.setExternalAccountNumber(toAccountNumber);
        request.setBeneficiaryName(toAccountHolderName);
        request.setExternalBankName(bankName != null ? bankName : "External Bank");
        request.setTransferType("EXTERNAL");
        
        return transactionService.createTransfer(request, user);
    }

    /**
     * Health check endpoint
     * GET /api/customer/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Customer service is healthy")
                .data("Customer operations service is running")
                .path(httpRequest.getRequestURI())
                .build()
        );
    }
}