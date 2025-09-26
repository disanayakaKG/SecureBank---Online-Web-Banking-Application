package com.bank.online_web_bank.controller;

import com.bank.online_web_bank.dto.request.UpdateProfileRequest;
import com.bank.online_web_bank.dto.request.TransferMoneyRequest;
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
import com.bank.online_web_bank.entity.User;
import com.bank.online_web_bank.entity.Account;
import com.bank.online_web_bank.enums.DocumentType;
import com.bank.online_web_bank.enums.UserRole;
import com.bank.online_web_bank.service.UserService;
import com.bank.online_web_bank.service.AccountService;
import com.bank.online_web_bank.service.TransactionService;
import com.bank.online_web_bank.service.LoanService;
import com.bank.online_web_bank.service.KYCDocumentService;
import com.bank.online_web_bank.service.SupportTicketService;
import com.bank.online_web_bank.service.BeneficiaryService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * CustomerController - University Level Customer Operations Controller
 * Handles all customer-facing banking operations
 * Industrial Grade Implementation for Banking System
 * 
 * Security: Only customers can access these endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CustomerController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private LoanService loanService;
    
    @Autowired
    private KYCDocumentService kycDocumentService;
    
    @Autowired
    private SupportTicketService supportTicketService;
    
    @Autowired
    private BeneficiaryService beneficiaryService;
    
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
     * Transfer Money
     * POST /api/customer/transactions/transfer
     */
    @PostMapping("/transactions/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> transferMoney(
            @Valid @RequestBody TransferMoneyRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        try {
            Long userId = validateCustomerSession(session);
            User currentUser = userService.getUserEntityById(userId);
            
            log.info("Money transfer attempt by customer: {} for amount: {}", 
                userId, request.getAmount());
            
            // Get the source account
            Account fromAccount = accountService.getAccountEntityById(request.getFromAccountId());
            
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
            
            TransactionResponse transaction = transactionService.createPayment(
                fromAccount,
                request.getAmount(),
                request.getDescription(),
                request.getReference(),
                request.getBeneficiaryName(),
                request.getExternalAccountNumber(),
                currentUser
            );
            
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
    
    // ========== LOAN OPERATIONS ==========
    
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
            User currentUser = userService.getUserEntityById(userId);
            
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